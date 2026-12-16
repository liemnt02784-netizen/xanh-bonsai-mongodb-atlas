package vn.edu.hsu.atlasapp.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import vn.edu.hsu.atlasapp.config.MongoConfig;
import vn.edu.hsu.atlasapp.dao.MongoProductDao;
import vn.edu.hsu.atlasapp.dao.MongoUserDao;

/**
 * Khi web khởi động: tạo DAO dùng chung. Khi web tắt: đóng MongoClient.
 *
 * @author Nhóm 3
 */
// @WebListener: Tomcat tự gọi lớp này khi bật và khi tắt web, không cần khai báo trong web.xml.
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        // ServletContext là "kho chung" của cả web: mọi servlet đều đọc được.
        ServletContext context = event.getServletContext();
        // Tạo DAO MỘT lần, dùng chung cho mọi request (controller lấy ra bằng getAttribute).
        // Muốn đổi sang SQL Server chỉ cần thay 2 dòng này bằng lớp DAO khác.
        context.setAttribute("productDao", new MongoProductDao());
        context.setAttribute("userDao", new MongoUserDao());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        // Web tắt thì đóng kết nối tới Atlas cho gọn.
        MongoConfig.close();
    }
}
