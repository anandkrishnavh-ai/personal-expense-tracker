package servlet;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            AppContext.initialize(event.getServletContext());
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to initialize Expense Tracker repositories", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        event.getServletContext().log("Expense Tracker application stopped.");
    }
}
