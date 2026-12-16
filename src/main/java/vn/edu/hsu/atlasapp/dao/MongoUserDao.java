package vn.edu.hsu.atlasapp.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import java.util.Date;
import java.util.Locale;
import java.util.Optional;
import org.bson.Document;
import vn.edu.hsu.atlasapp.config.MongoConfig;
import vn.edu.hsu.atlasapp.model.User;

/**
 * Cài đặt {@link UserDao} bằng MongoDB Java driver.
 *
 * <p>Unique index trên {@code usernameLower} chống hai tài khoản trùng tên, kể cả
 * khi hai request đăng ký cùng lúc.</p>
 *
 * @author Nhóm 3
 */
public class MongoUserDao implements UserDao {

    // Đã tạo unique index chưa (chỉ tạo một lần mỗi lần bật web).
    private volatile boolean indexReady;

    private MongoCollection<Document> users() {
        // Collection users trên Atlas.
        MongoCollection<Document> users = MongoConfig.getDatabase().getCollection("users");
        if (!indexReady) {
            // Gọi lại nhiều lần cũng không sao: index đã có thì MongoDB bỏ qua
            users.createIndex(Indexes.ascending("usernameLower"), new IndexOptions().unique(true));
            indexReady = true;
        }
        return users;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        // Tìm theo tên viết thường nên gõ "Liem" hay "liem" đều ra một tài khoản.
        // Filters.eq coi chữ người gõ là GIÁ TRỊ, không thể biến thành lệnh (chống NoSQL injection).
        Document d = users().find(Filters.eq("usernameLower", username.toLowerCase(Locale.ROOT))).first();
        if (d == null) {
            return Optional.empty();
        }
        return Optional.of(new User(d.getObjectId("_id").toHexString(), d.getString("username"),
                d.getString("passwordHash"), d.getDate("createdAt").toInstant()));
    }

    @Override
    public String insert(User user) {
        // Document tài khoản: tên gốc, tên viết thường, chuỗi băm mật khẩu, ngày tạo.
        // KHÔNG có mật khẩu gốc.
        Document d = new Document("username", user.getUsername())
                .append("usernameLower", user.getUsername().toLowerCase(Locale.ROOT))
                .append("passwordHash", user.getPasswordHash())
                .append("createdAt", Date.from(user.getCreatedAt()));
        // Trùng tên thì unique index làm insertOne ném lỗi DUPLICATE_KEY (AccountController bắt).
        users().insertOne(d);
        return d.getObjectId("_id").toHexString();
    }
}
