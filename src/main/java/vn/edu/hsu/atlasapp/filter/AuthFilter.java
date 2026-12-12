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
@WebFilter("/product/*")
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            ControllerHelper.flash(request, "warning", "Vui lòng đăng nhập để xem sản phẩm.");
            ControllerHelper.redirect(request, response, "/account/login");
            return;
        }
        chain.doFilter(request, response);
    }
}
