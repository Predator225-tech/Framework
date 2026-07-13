package framework.listener;

import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.ServletContext;
import framework.util.MethodClassMapping;
import framework.util.UrlMethod;
import framework.util.Util;
import framework.annotation.Controller;

import java.util.Map;
import java.util.HashMap;
import java.util.List;

@WebListener
public class MyServletContextListener implements ServletContextListener{
    @Override
    public void contextInitialized(jakarta.servlet.ServletContextEvent servletContextEvent) {
        ServletContext context = servletContextEvent.getServletContext();
        String controllerPackage = context.getInitParameter("controllerPackage");
        List<String> packages = List.of(controllerPackage);

        Map<UrlMethod, MethodClassMapping> listUrlMapping = new HashMap<>();
        Util.getClassAnnotation(packages, listUrlMapping, Controller.class);

        if (!listUrlMapping.isEmpty()) {
            context.setAttribute("listUrlMapping", listUrlMapping);
            context.setAttribute("preffix", "/WEB-INF/views/");
            context.setAttribute("suffix", ".jsp");
            System.out.println("listUrlMapping a ete mis dans ServletContext.");
        } else {
            System.out.println("listUrlMapping est vide. Aucun mapping d'URL trouvé.");
        }
        
    }
}