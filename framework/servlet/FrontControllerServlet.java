package framework.servlet;

import java.io.PrintWriter;

import framework.annotation.Controller;
import framework.util.Util;
import framework.util.MethodClassMapping;
import framework.util.ModelAndView;
import framework.util.UrlMethod;
import jakarta.servlet.http.*;
import jakarta.servlet.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
public class FrontControllerServlet extends HttpServlet {
    private Map<UrlMethod, MethodClassMapping> listUrlMapping = new HashMap<>();
    private String prefix = null;
    private String suffix = null;

    public void init() throws ServletException {
        listUrlMapping = (Map<UrlMethod, MethodClassMapping>) getServletContext().getAttribute("listUrlMapping");
        prefix = (String) getServletContext().getAttribute("preffix");
        suffix = (String) getServletContext().getAttribute("suffix");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException {
        processRequest(req, res);
    }

    @Override 
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException {
        processRequest(req, res);
    }

    private void processRequest(HttpServletRequest req, HttpServletResponse res) throws ServletException {
        res.setContentType("text/html");
        String urlName = req.getRequestURI().substring(req.getContextPath().length());
        PrintWriter out = null;
        UrlMethod requestKey = new UrlMethod(urlName, req.getMethod());
        MethodClassMapping mapping = listUrlMapping.get(requestKey); 
        try {
            out = new PrintWriter(res.getWriter());
        } catch (Exception e) {
            throw new ServletException("Error occurred while processing request", e);
        }
       
        
        if (mapping != null) {
            Object mv = invokeMethod(mapping);

            if (mv instanceof ModelAndView) {
                traiterModelAndView((ModelAndView) mv, req, res);
            } else {
                out.println("<tr><td colspan=\"4\">Le résultat de la méthode n'est pas un ModelAndView</td></tr>");
            }

            out.print(urlName);
            out.println("<table border='1'>");
            out.println("<tr><th>URL</th><th>Classe</th><th>Méthode</th><th>HTTP Method</th></tr>");
            out.println("<tr><td>" + requestKey.getUrl() + "</td><td>");
            out.println(mapping.getClasse().getName() + "</td><td>");
            out.println(mapping.getMethode().getName() + "</td><td>");
            out.println(requestKey.getMethod() + "</td></tr>");

        } else {
            out.println("L'URL n'est pas accessible , voici la liste des URL accessibles : <br>");

            for (UrlMethod key : listUrlMapping.keySet()) {
                MethodClassMapping m = listUrlMapping.get(key);
                out.println("<tr><td>" + key.getUrl() + "</td><td>");
                out.println(m.getClasse().getName() + "</td><td>");
                out.println(m.getMethode().getName() + "</td><td>");
                out.println(key.getMethod() + "</td></tr>");
            }
        }

        out.println("</table>");

        if (listUrlMapping.size() == 0) {
            out.println("<tr><td colspan=\"4\">Aucune URL a été trouvée</td></tr>");
        }
    }

    private Object invokeMethod(MethodClassMapping mapping) throws ServletException {
        try {
            Object instance = mapping.getClasse().getDeclaredConstructor().newInstance();

            return mapping.getMethode().invoke(instance);
        } catch (Exception e) {
            throw new ServletException("Error occurred while invoking method", e);
        }
    }

    public void traiterModelAndView(ModelAndView mv, HttpServletRequest req, HttpServletResponse res) throws ServletException {
        if (mv != null) {
            String viewName = mv.getViewName();
            Map<String, Object> model = mv.getModel();

            for (Map.Entry<String, Object> entry : model.entrySet()) {
                req.setAttribute(entry.getKey(), entry.getValue());
            }

            try {
                req.getRequestDispatcher(prefix + viewName + suffix).forward(req, res);
            } catch (Exception e) {
                throw new ServletException("Erreur lors du forwarding vers la vue", e);
            }
        }

    }
}