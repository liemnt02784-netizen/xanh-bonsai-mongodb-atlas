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

    private volatile boolean indexReady;

    private MongoCollection<Document> users() {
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
        Document d = users().find(Filters.eq("usernameLower", username.toLowerCase(Locale.ROOT))).first();
        if (d == null) {
            return Optional.empty();
        }
        return Optional.of(new User(d.getObjectId("_id").toHexString(), d.getString("username"),
                d.getString("passwordHash"), d.getDate("createdAt").toInstant()));
    }

    @Override
    public String insert(User user) {
        Document d = new Document("username", user.getUsername())
                .append("usernameLower", user.getUsername().toLowerCase(Locale.ROOT))
                .append("passwordHash", user.getPasswordHash())
                .append("createdAt", Date.from(user.getCreatedAt()));
        users().insertOne(d);
        return d.getObjectId("_id").toHexString();
    }
}
