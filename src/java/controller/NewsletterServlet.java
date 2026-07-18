package controller;

import dal.NewsletterJPADAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "NewsletterServlet", urlPatterns = {"/subscribe"})
public class NewsletterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        
        if (email != null && !email.trim().isEmpty()) {
            NewsletterJPADAO dao = new NewsletterJPADAO();
            boolean success = dao.subscribe(email);
            
            if (success) {
                request.getSession().setAttribute("newsletterMsg", "Thank you for joining our newsletter!");
            } else {
                request.getSession().setAttribute("newsletterError", "You are already subscribed or an error occurred.");
            }
        }
        
        response.sendRedirect(request.getHeader("Referer") != null ? request.getHeader("Referer") : "home");
    }
}
