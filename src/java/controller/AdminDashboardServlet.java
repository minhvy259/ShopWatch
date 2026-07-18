package controller;

import dal.NewsletterJPADAO;
import dal.ProductDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Account;
import model.Newsletter;
import model.Product;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/adminDashboard"})
public class AdminDashboardServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("acc");
        
        // Security Check: Only admins can access
        if (acc == null || !acc.isAdmin()) {
            response.sendRedirect("home");
            return;
        }

        ProductDAO dao = new ProductDAO();
        List<Product> list = dao.getAllProducts();
        
        NewsletterJPADAO nDao = new NewsletterJPADAO();
        List<Newsletter> newsletters = nDao.getAllNewsletters();
        
        request.setAttribute("products", list);
        request.setAttribute("newsletters", newsletters);
        request.getRequestDispatcher("AdminDashboard.jsp").forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}
