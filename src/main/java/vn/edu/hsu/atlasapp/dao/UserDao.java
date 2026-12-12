package vn.edu.hsu.atlasapp.dao;

import java.util.Optional;
import vn.edu.hsu.atlasapp.model.User;

/**
 * Hợp đồng truy cập dữ liệu tài khoản (collection {@code users}).
 *
 * @author Nhóm 3
 */
public interface UserDao {

    /**
     * Tìm tài khoản theo tên đăng nhập (không phân biệt hoa thường).
     *
     * @param username tên đăng nhập đã trim
     * @return Optional chứa user nếu tồn tại
     */
    Optional<User> findByUsername(String username);

    /**
     * Thêm tài khoản mới. Cần có unique index trên {@code username} để chống trùng.
     *
     * @param user user hợp lệ, passwordHash đã băm, chưa có id
     * @return id (chuỗi hex) do MongoDB sinh
     */
    String insert(User user);
}
