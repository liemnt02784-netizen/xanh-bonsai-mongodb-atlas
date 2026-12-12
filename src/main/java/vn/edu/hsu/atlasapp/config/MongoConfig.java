package vn.edu.hsu.atlasapp.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

/**
 * Cấu hình kết nối MongoDB Atlas, tương đương {@code DatabaseConfig} của demo JDBC.
 *
 * <p>Khác JDBC: không mở một Connection cho mỗi lần dùng. {@link MongoClient} tự
 * quản lý nhóm kết nối bên trong và an toàn khi nhiều request dùng chung, nên cả
 * ứng dụng chỉ tạo <b>một</b> MongoClient và đóng khi tắt web.</p>
 *
 * <p>Chuỗi kết nối và tên database đọc từ biến môi trường {@code MONGODB_URI} và
 * {@code MONGODB_DB}, không ghi trong mã nguồn vì chuỗi kết nối chứa mật khẩu.</p>
 *
 * @author Nhóm 3
 */
public final class MongoConfig {

    /** Tên database dùng khi chưa đặt biến môi trường MONGODB_DB. */
    private static final String DEFAULT_DB = "atlas_product_app";

    private static MongoClient client;

    private MongoConfig() {
        // Không cho tạo object của utility class.
    }

    /**
     * Lấy database của ứng dụng; tạo MongoClient ở lần gọi đầu tiên.
     *
     * @return database dùng chung cho các DAO
     * @throws IllegalStateException khi chưa đặt biến môi trường MONGODB_URI
     */
    public static synchronized MongoDatabase getDatabase() {
        if (client == null) {
            String uri = System.getenv("MONGODB_URI");
            if (uri == null || uri.isBlank()) {
                throw new IllegalStateException(
                        "Thiếu biến môi trường MONGODB_URI. Đặt biến rồi mở lại NetBeans.");
            }
            client = MongoClients.create(uri.trim());
        }
        String dbName = System.getenv("MONGODB_DB");
        if (dbName == null || dbName.isBlank()) {
            dbName = DEFAULT_DB;
        }
        return client.getDatabase(dbName.trim());
    }

    /**
     * Đóng MongoClient và trả lại kết nối; gọi khi web application dừng.
     */
    public static synchronized void close() {
        if (client != null) {
            client.close();
            client = null;
        }
    }
}
