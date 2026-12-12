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
@WebServlet("/WEB-INF/home")
public final class HomeController extends HttpServlet {

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("index".equals(request.getAttribute("action"))) {
            ControllerHelper.view(request, response, "index");
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
