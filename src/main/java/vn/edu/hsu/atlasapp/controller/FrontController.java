package vn.edu.hsu.atlasapp.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * Nhận mọi request dạng /controller/action rồi forward tới controller con.
 *
 * @author Nhóm 3
 */
@WebServlet(name = "frontController", urlPatterns = "/")
public final class FrontController extends HttpServlet {

    private static final Set<String> CONTROLLERS = Set.of("home", "account", "product");

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Đặt UTF-8 trước khi đọc tham số để không lỗi tiếng Việt
        request.setCharacterEncoding("UTF-8");
        // Chuẩn hóa thành /controller/action/ để luôn tách được 2 phần
        String[] parts = (request.getServletPath() + "/").split("/", -1);
        String controller = parts[1].isBlank() ? "home" : parts[1];
        String action = parts.length < 3 || parts[2].isBlank() ? "index" : parts[2];
        // Chỉ forward tới controller đã biết để tránh vòng lặp
        if (!CONTROLLERS.contains(controller)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        request.setAttribute("controller", controller);
        request.setAttribute("action", action);
        request.getRequestDispatcher("/WEB-INF/" + controller).forward(request, response);
    }
}
