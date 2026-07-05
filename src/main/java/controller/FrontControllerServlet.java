package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import annotation.Controller;
import annotation.ControllerMapping;
import annotation.URLMapping;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class FrontControllerServlet extends HttpServlet {
    // La liste utilise maintenant explicitement la classe ControllerMapping
    private List<ControllerMapping> mappings = new ArrayList<>();

    @Override
    public void init() throws ServletException {
        try {
            String packageToScan = getServletConfig().getInitParameter("packageToScan");
            if (packageToScan == null || packageToScan.isBlank()) {
                throw new ServletException("Missing init-param: packageToScan");
            }
            scanPackage(packageToScan.trim());
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void scanPackage(String packageName) throws Exception {
        String path = packageName.replace('.', '/');
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        URL resource = loader.getResource(path);
        if (resource == null) return;

        File directory = new File(resource.getFile());
        if (directory.exists()) {
            for (File file : directory.listFiles()) {
                if (file.getName().endsWith(".class")) {
                    String className = packageName + "." + file.getName().replace(".class", "");
                    Class<?> cls = Class.forName(className);
                    
                    if (cls.isAnnotationPresent(Controller.class)) {
                        for (Method m : cls.getDeclaredMethods()) {
                            if (m.isAnnotationPresent(URLMapping.class)) {
                                String url = m.getAnnotation(URLMapping.class).value();
                                // Ici, la classe ControllerMapping est bien trouvée
                                mappings.add(new ControllerMapping(cls, m, url));
                            }
                        }
                    }
                }
            }
        }
        for (ControllerMapping mapping : mappings) {
            System.out.println("[MandresyFramework] mapping: " + mapping);
        }
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        for (ControllerMapping mapping : mappings) {
            if (mapping.getUrl().equals(path)) {
                try {
                    Object instance = mapping.getControllerClass().getDeclaredConstructor().newInstance();
                    Object result = mapping.getMethod().invoke(instance);
                    res.getWriter().println(result);
                    return;
                } catch (Exception e) {
                    res.sendError(500, e.getMessage());
                    return;
                }
            }
        }
        res.sendError(404, "Aucun mapping pour : " + path);
    }
}