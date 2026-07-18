package controller;

import dal.WishlistDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Account;

@WebServlet(name = "ToggleWishlistServlet", urlPatterns = {"/toggleWishlist"})
public class ToggleWishlistServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        HttpSession session = request.getSession();
        Account account = (Account) session.getAttribute("acc");
        
        if (account == null) {
            out.print("{\"status\":\"error\", \"message\":\"Please login to use wishlist\"}");
            return;
        }
        
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            WishlistDAO dao = new WishlistDAO();
            
            if (dao.isInWishlist(account.getId(), productId)) {
                dao.removeFromWishlist(account.getId(), productId);
                out.print("{\"status\":\"removed\", \"message\":\"Removed from wishlist\"}");
            } else {
                if (dao.addToWishlist(account.getId(), productId)) {
                    out.print("{\"status\":\"added\", \"message\":\"Added to wishlist\"}");
                } else {
                    out.print("{\"status\":\"error\", \"message\":\"Failed to save to wishlist.\"}");
                }
            }
        } catch (Exception e) {
            out.print("{\"status\":\"error\", \"message\":\"System error occurred.\"}");
        }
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
