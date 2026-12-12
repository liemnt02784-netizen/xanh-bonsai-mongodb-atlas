package vn.edu.hsu.atlasapp.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

/**
 * Chương trình chạy riêng (có hàm main) để thử kết nối Atlas:
 * ghi một document vào collection "thu_nghiem", đọc lại, rồi xóa.
 * Không in connection string ra màn hình vì trong đó có mật khẩu.
 */
public class ThuKetNoiAtlas {

    public static void main(String[] args) {
        // Đọc cấu hình từ biến môi trường, không ghi cứng trong code
        String uri = System.getenv("MONGODB_URI");
        String dbName = System.getenv("MONGODB_DB");
        if (uri == null || uri.isBlank()) {
            System.out.println("THIẾU biến MONGODB_URI. Đã đặt biến và mở lại NetBeans chưa?");
            return;
        }
        if (dbName == null || dbName.isBlank()) {
            dbName = "atlas_product_app";
        }

        // MongoClient tự quản lý nhóm kết nối; try-with-resources để đóng khi xong
        try (MongoClient client = MongoClients.create(uri)) {
            MongoDatabase db = client.getDatabase(dbName);
            MongoCollection<Document> col = db.getCollection("thu_nghiem");

            // 1. Ghi (Create): một document là các cặp khóa-giá trị, giống JSON
            Document doc = new Document("ten", "Liêm").append("ghiChu", "Hello Atlas");
            col.insertOne(doc);
            System.out.println("Đã ghi, _id = " + doc.getObjectId("_id"));

            // 2. Đọc (Read): tìm lại đúng document vừa ghi theo _id
            Document tim = col.find(new Document("_id", doc.getObjectId("_id"))).first();
            System.out.println("Đọc lại được: " + (tim == null ? "KHÔNG THẤY" : tim.toJson()));

            // 3. Xóa (Delete): dọn dữ liệu thử
            col.deleteOne(new Document("_id", doc.getObjectId("_id")));
            System.out.println("Đã xóa document thử. Kết nối Atlas OK!");
        } catch (Exception e) {
            // Chỉ in loại lỗi và thông điệp ngắn, tránh lộ URI
            System.out.println("LỖI: " + e.getClass().getSimpleName());
        }
    }
}
