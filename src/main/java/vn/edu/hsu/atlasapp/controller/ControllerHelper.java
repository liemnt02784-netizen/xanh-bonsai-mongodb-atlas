package vn.edu.hsu.atlasapp.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Thao tác chung của controller: chọn view, redirect, flash message.
 *
 * @author Nhóm 3
 */
public final class ControllerHelper {

    private ControllerHelper() {
    }

    /**
     * Forward tới /WEB-INF/{controller}/{view}.jsp.
     *
     * @param request request hiện tại
     * @param response response hiện tại
     * @param view tên file JSP không có đuôi
     * @throws ServletException khi forward thất bại
     * @throws IOException khi không ghi được response
     */
    public static void view(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        String controller = (String) request.getAttribute("controller");
        request.getRequestDispatcher("/WEB-INF/%s/%s.jsp".formatted(controller, view))
                .forward(request, response);
    }

    /**
     * Redirect trong ứng dụng (PRG: xử lý POST xong thì chuyển sang GET).
     *
     * @param request request hiện tại
     * @param response response hiện tại
     * @param path đường dẫn bắt đầu bằng /
     * @throws IOException khi không ghi được response
     */
    public static void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    /**
     * Lưu thông báo một lần vào session; tag alert hiện xong sẽ xóa.
     *
     * @param request request hiện tại
     * @param type success, warning hoặc danger
     * @param message nội dung
     */
    public static void flash(HttpServletRequest request, String type, String message) {
        HttpSession session = request.getSession();
        session.setAttribute("flashType", type);
        session.setAttribute("flashMessage", message);
    }

    /**
     * Lấy tham số đã bỏ khoảng trắng thừa, không bao giờ null.
     *
     * @param request request hiện tại
     * @param name tên tham số
     * @return giá trị hoặc chuỗi rỗng
     */
    public static String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }
}
