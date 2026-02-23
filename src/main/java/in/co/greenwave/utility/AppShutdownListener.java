package in.co.greenwave.utility;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppShutdownListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("🔥 Application shutting down");

        try {
            ReaderManager rm =
                (ReaderManager) sce.getServletContext()
                .getAttribute("readerManager");

            if (rm != null) {
                rm.disconnectReader();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

