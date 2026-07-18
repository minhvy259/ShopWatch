package controller;

import dal.ProductDAO;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Product;

@WebServlet(name = "SearchServlet", urlPatterns = {"/search"})
public class SearchServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        
        String txtSearch = request.getParameter("txt");
        if (txtSearch == null) {
            txtSearch = "";
        }
        
        ProductDAO dao = new ProductDAO();
        List<Product> list = dao.searchProductByName(txtSearch);
        
        request.setAttribute("txtS", txtSearch);
        request.setAttribute("listP", list);

        // Fetch wishlist IDs if user is logged in
        HttpSession session = request.getSession();
        model.Account acc = (model.Account) session.getAttribute("acc");
        if (acc != null) {
            dal.WishlistDAO wDao = new dal.WishlistDAO();
            request.setAttribute("wishlistIds", wDao.getWishlistProductIds(acc.getId()));
        }

        request.getRequestDispatcher("index.jsp").forward(request, response);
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
