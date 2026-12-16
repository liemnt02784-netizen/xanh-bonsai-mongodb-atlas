package vn.edu.hsu.atlasapp.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Trang chủ.
 *
 * @author Nhóm 3
 */
// Controller trang chủ. Chỉ FrontController mới forward tới được (vì nằm trong /WEB-INF).
@WebServlet("/WEB-INF/home")
public final class HomeController extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("index".equals(request.getAttribute("action"))) {
            // Hiện /WEB-INF/home/index.jsp
            ControllerHelper.view(request, response, "index");
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
