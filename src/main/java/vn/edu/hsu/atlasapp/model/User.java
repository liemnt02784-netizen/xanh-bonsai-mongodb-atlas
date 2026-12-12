package vn.edu.hsu.atlasapp.model;

import java.time.Instant;

/**
 * Tài khoản người dùng lưu trong collection {@code users} của MongoDB Atlas.
 *
 * <p>Chỉ lưu {@code passwordHash} (BCrypt), tuyệt đối không lưu mật khẩu thô.</p>
 *
 * @author Nhóm 3
 */
public class User {

    private String id;
    private String username;
    private String passwordHash;
    private Instant createdAt;

    /** Tạo user rỗng. */
    public User() {
    }

    /**
     * Tạo user đầy đủ dữ liệu.
     *
     * @param id chuỗi hex của _id, null nếu chưa lưu
     * @param username tên đăng nhập (duy nhất, không phân biệt hoa thường)
     * @param passwordHash mật khẩu đã băm BCrypt
     * @param createdAt thời điểm tạo tài khoản
     */
    public User(String id, String username, String passwordHash, Instant createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Instant getCreatedAt() { return createdAt; }

    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
