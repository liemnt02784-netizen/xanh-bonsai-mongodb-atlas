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
// Mẫu Front Controller: "/" nghĩa là servlet này nhận MỌI đường dẫn của web
// (trừ /assets/* đã giao cho servlet mặc định trong web.xml).
@WebServlet(name = "frontController", urlPatterns = "/")
public final class FrontController extends HttpServlet {

    // Danh sách controller hợp lệ. Mỗi tên ứng với một servlet đặt ở /WEB-INF/<tên>.
    private static final Set<String> CONTROLLERS = Set.of("home", "account", "product");

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Đặt UTF-8 trước khi đọc tham số để không lỗi tiếng Việt
        request.setCharacterEncoding("UTF-8");
        // Chuẩn hóa thành /controller/action/ để luôn tách được 2 phần
        // Ví dụ /product/create  ->  parts = ["", "product", "create", ""]
        String[] parts = (request.getServletPath() + "/").split("/", -1);
        // Phần 1 là tên controller, bỏ trống thì về trang chủ (home).
        String controller = parts[1].isBlank() ? "home" : parts[1];
        // Phần 2 là tên việc cần làm (action), bỏ trống thì là index.
        String action = parts.length < 3 || parts[2].isBlank() ? "index" : parts[2];
        // Chỉ forward tới controller đã biết để tránh vòng lặp
        if (!CONTROLLERS.contains(controller)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        // Gắn vào request để controller con và ControllerHelper.view() đọc lại.
        request.setAttribute("controller", controller);
        request.setAttribute("action", action);
        // forward: chuyển tiếp NGAY TRONG server, đường dẫn trên trình duyệt không đổi.
        // Controller con nằm trong /WEB-INF nên người ngoài không gõ thẳng đường dẫn tới được.
        request.getRequestDispatcher("/WEB-INF/" + controller).forward(request, response);
    }
}
