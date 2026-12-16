package vn.edu.hsu.atlasapp.controller;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;
import vn.edu.hsu.atlasapp.dao.UserDao;
import vn.edu.hsu.atlasapp.model.User;

/**
 * Đăng ký, đăng nhập, đăng xuất.
 *
 * @author Nhóm 3
 */
// Nhận các đường dẫn /account/... do FrontController chuyển tới.
@WebServlet("/WEB-INF/account")
public final class AccountController extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // action do FrontController tách sẵn: login, register hoặc logout.
        String action = (String) request.getAttribute("action");
        // GET = mở trang form; POST = người dùng bấm nút gửi form.
        boolean post = "POST".equals(request.getMethod());
        switch (action) {
            case "login" -> {
                if (post) {
                    login(request, response);
                } else {
                    ControllerHelper.view(request, response, "login");
                }
            }
            case "register" -> {
                if (post) {
                    register(request, response);
                } else {
                    ControllerHelper.view(request, response, "register");
                }
            }
            case "logout" -> {
                // Chỉ nhận POST để một đường link không thể tự đăng xuất người dùng
                if (post) {
                    logout(request, response);
                } else {
                    response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
                }
            }
            // action lạ thì báo 404 (không tìm thấy).
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** Lấy DAO tài khoản dùng chung mà AppListener đã tạo lúc bật web. */
    private UserDao userDao() {
        return (UserDao) getServletContext().getAttribute("userDao");
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // param(): lấy ô username, bỏ khoảng trắng hai đầu, không có thì là chuỗi rỗng.
        String username = ControllerHelper.param(request, "username");
        // Mật khẩu KHÔNG trim, vì khoảng trắng cũng là một phần của mật khẩu.
        String password = request.getParameter("password");
        // Tìm tài khoản theo tên. Optional = "có thể có, có thể không".
        Optional<User> user = username.isEmpty() ? Optional.empty() : userDao().findByUsername(username);
        // BCrypt.checkpw băm mật khẩu vừa gõ rồi so với chuỗi băm đã lưu.
        // Không bao giờ lưu hay so mật khẩu gốc.
        if (user.isEmpty() || password == null || !BCrypt.checkpw(password, user.get().getPasswordHash())) {
            // Không nói rõ sai tên hay sai mật khẩu
            invalid(request, response, "login", "Sai tên đăng nhập hoặc mật khẩu.");
            return;
        }
        // Lấy (hoặc tạo) phiên, rồi đổi mã phiên ngay dòng dưới.
        request.getSession();
        request.changeSessionId(); // chống session fixation
        // Từ đây phiên mang mã mới, kẻ xấu biết mã cũ cũng vô dụng.
        HttpSession session = request.getSession();
        // Ghi tên người dùng vào phiên: AuthFilter thấy loginUser thì cho vào /product/*.
        session.setAttribute("loginUser", user.get().getUsername());
        // flash: câu thông báo lưu trong session, trang kế tiếp hiện một lần rồi xóa.
        ControllerHelper.flash(request, "success", "Đăng nhập thành công.");
        // Redirect sau khi xử lý POST (mẫu PRG): F5 không gửi lại form đăng nhập.
        ControllerHelper.redirect(request, response, "/product/index");
    }

    private void register(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = ControllerHelper.param(request, "username");
        String password = request.getParameter("password");
        // Ô "nhập lại mật khẩu".
        String confirm = request.getParameter("confirm");
        // VALIDATE tên: 3-30 ký tự, chỉ chữ không dấu, số, dấu gạch dưới.
        if (!username.matches("[A-Za-z0-9_]{3,30}")) {
            invalid(request, response, "register", "Tên đăng nhập 3-30 ký tự: chữ không dấu, số, dấu _.");
            return;
        }
        // BCrypt chỉ dùng 72 byte đầu của mật khẩu
        // VALIDATE mật khẩu: ít nhất 6 ký tự, không quá 72 byte.
        if (password == null || password.length() < 6
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            invalid(request, response, "register", "Mật khẩu từ 6 đến 72 ký tự.");
            return;
        }
        // Hai ô mật khẩu phải giống nhau.
        if (!password.equals(confirm)) {
            invalid(request, response, "register", "Mật khẩu nhập lại không khớp.");
            return;
        }
        // Hỏi database xem tên đã có người dùng chưa (kiểm tra sớm để báo lỗi đẹp).
        if (userDao().findByUsername(username).isPresent()) {
            invalid(request, response, "register", "Tên đăng nhập đã tồn tại.");
            return;
        }
        // gensalt() tạo "muối" ngẫu nhiên: hai người cùng mật khẩu vẫn ra hai chuỗi băm khác nhau.
        try {
            userDao().insert(new User(null, username, BCrypt.hashpw(password, BCrypt.gensalt()), Instant.now()));
        } catch (MongoWriteException e) {
            // Hai người đăng ký cùng tên đúng cùng lúc: unique index của MongoDB chặn người thứ hai
            // và ném lỗi DUPLICATE_KEY. Lỗi khác thì ném tiếp để hiện trang 500.
            if (e.getError().getCategory() != ErrorCategory.DUPLICATE_KEY) {
                throw e;
            }
            invalid(request, response, "register", "Tên đăng nhập đã tồn tại.");
            return;
        }
        ControllerHelper.flash(request, "success", "Đăng ký thành công, mời bạn đăng nhập.");
        // Đăng ký xong thì chuyển sang trang đăng nhập.
        ControllerHelper.redirect(request, response, "/account/login");
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        // Đăng xuất: hủy toàn bộ phiên, loginUser mất theo.
        if (session != null) {
            session.invalidate();
        }
        ControllerHelper.flash(request, "success", "Bạn đã đăng xuất.");
        ControllerHelper.redirect(request, response, "/account/login");
    }

    /** Dữ liệu sai: trả 422 và forward lại form, giữ tên đã nhập. */
    private void invalid(HttpServletRequest request, HttpServletResponse response, String view, String error)
            throws ServletException, IOException {
        // 422 = dữ liệu gửi lên không hợp lệ. Hiện lại form kèm câu lỗi.
        response.setStatus(422);
        request.setAttribute("error", error);
        ControllerHelper.view(request, response, view);
    }
}
