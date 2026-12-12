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
@WebServlet("/WEB-INF/account")
public final class AccountController extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = (String) request.getAttribute("action");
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
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private UserDao userDao() {
        return (UserDao) getServletContext().getAttribute("userDao");
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = ControllerHelper.param(request, "username");
        String password = request.getParameter("password");
        Optional<User> user = username.isEmpty() ? Optional.empty() : userDao().findByUsername(username);
        if (user.isEmpty() || password == null || !BCrypt.checkpw(password, user.get().getPasswordHash())) {
            // Không nói rõ sai tên hay sai mật khẩu
            invalid(request, response, "login", "Sai tên đăng nhập hoặc mật khẩu.");
            return;
        }
        request.getSession();
        request.changeSessionId(); // chống session fixation
        HttpSession session = request.getSession();
        session.setAttribute("loginUser", user.get().getUsername());
        ControllerHelper.flash(request, "success", "Đăng nhập thành công.");
        ControllerHelper.redirect(request, response, "/product/index");
    }

    private void register(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = ControllerHelper.param(request, "username");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");
        if (!username.matches("[A-Za-z0-9_]{3,30}")) {
            invalid(request, response, "register", "Tên đăng nhập 3-30 ký tự: chữ không dấu, số, dấu _.");
            return;
        }
        // BCrypt chỉ dùng 72 byte đầu của mật khẩu
        if (password == null || password.length() < 6
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            invalid(request, response, "register", "Mật khẩu từ 6 đến 72 ký tự.");
            return;
        }
        if (!password.equals(confirm)) {
            invalid(request, response, "register", "Mật khẩu nhập lại không khớp.");
            return;
        }
        if (userDao().findByUsername(username).isPresent()) {
            invalid(request, response, "register", "Tên đăng nhập đã tồn tại.");
            return;
        }
        try {
            userDao().insert(new User(null, username, BCrypt.hashpw(password, BCrypt.gensalt()), Instant.now()));
        } catch (MongoWriteException e) {
            if (e.getError().getCategory() != ErrorCategory.DUPLICATE_KEY) {
                throw e;
            }
            invalid(request, response, "register", "Tên đăng nhập đã tồn tại.");
            return;
        }
        ControllerHelper.flash(request, "success", "Đăng ký thành công, mời bạn đăng nhập.");
        ControllerHelper.redirect(request, response, "/account/login");
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        ControllerHelper.flash(request, "success", "Bạn đã đăng xuất.");
        ControllerHelper.redirect(request, response, "/account/login");
    }

    /** Dữ liệu sai: trả 422 và forward lại form, giữ tên đã nhập. */
    private void invalid(HttpServletRequest request, HttpServletResponse response, String view, String error)
            throws ServletException, IOException {
        response.setStatus(422);
        request.setAttribute("error", error);
        ControllerHelper.view(request, response, view);
    }
}
