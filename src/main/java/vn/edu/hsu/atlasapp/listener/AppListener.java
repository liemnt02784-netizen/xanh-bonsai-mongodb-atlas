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
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        context.setAttribute("productDao", new MongoProductDao());
        context.setAttribute("userDao", new MongoUserDao());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        MongoConfig.close();
    }
}
