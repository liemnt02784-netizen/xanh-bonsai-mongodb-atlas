package vn.edu.hsu.atlasapp.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import vn.edu.hsu.atlasapp.controller.ControllerHelper;

/**
 * Chặn /product/* với người chưa đăng nhập.
 *
 * @author Nhóm 3
 */
// Filter chạy TRƯỚC servlet. Chỉ áp dụng cho đường dẫn bắt đầu bằng /product/.
// Trang chủ, đăng nhập, đăng ký và /assets/ không đi qua đây.
@WebFilter("/product/*")
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // getSession(false): chỉ lấy phiên nếu đã có, KHÔNG tạo phiên mới cho người lạ.
        HttpSession session = request.getSession(false);
        // loginUser được ghi lúc đăng nhập thành công (AccountController.login).
        // Không có thì coi như chưa đăng nhập.
        if (session == null || session.getAttribute("loginUser") == null) {
            ControllerHelper.flash(request, "warning", "Vui lòng đăng nhập để xem sản phẩm.");
            // Bảo trình duyệt chuyển sang trang đăng nhập; câu nhắc ở trên hiện ở trang đó.
            ControllerHelper.redirect(request, response, "/account/login");
            // Dừng tại đây: request KHÔNG đi tiếp tới controller.
            return;
        }
        // Đã đăng nhập: cho request đi tiếp tới FrontController.
        chain.doFilter(request, response);
    }
}
