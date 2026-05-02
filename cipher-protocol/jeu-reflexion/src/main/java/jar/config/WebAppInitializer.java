package jar.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * ✅ Replaces BOTH web.xml AND the old Spring Boot main class.
 *    Tomcat automatically detects this class on startup.
 *
 *    Root context   → DatabaseConfig  (database, repositories)
 *    Servlet context → WebMvcConfig   (controllers, views, static files)
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] { DatabaseConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] { WebMvcConfig.class };
    }

    // Map Spring's DispatcherServlet to handle all requests "/"
    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}
