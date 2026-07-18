package controller;

import dal.CategoryDAO;
import dal.ProductDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Category;
import model.Product;

@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        
        String indexPage = request.getParameter("index");
        if (indexPage == null) {
            indexPage = "1";
        }
        int index = Integer.parseInt(indexPage);
        int pageSize = 8; // Number of products per page

        String sort = request.getParameter("sort");
        if (sort == null) sort = "featured";
        
        int cid = 0; // Home is category 0 (all)
        
        ProductDAO pDao = new ProductDAO();
        CategoryDAO cDao = new CategoryDAO();
        
        int total = pDao.getTotalProductCountAdv(sort, cid);
        int endPage = total / pageSize;
        if (total % pageSize != 0) {
            endPage++;
        }
        
        List<Product> listP = pDao.getProductsAdv(sort, cid, index, pageSize);
        List<Category> listC = cDao.getAllCategories();
        
        // Ensure cart exists in session for header badge
        HttpSession session = request.getSession();
        if (session.getAttribute("cart") == null) {
            session.setAttribute("cart", new model.Cart());
        }
        
        // Fetch wishlist IDs if user is logged in
        model.Account acc = (model.Account) session.getAttribute("acc");
        if (acc != null) {
            dal.WishlistDAO wDao = new dal.WishlistDAO();
            request.setAttribute("wishlistIds", wDao.getWishlistProductIds(acc.getId()));
        }
        
        request.setAttribute("listP", listP);
        request.setAttribute("listC", listC);
        request.setAttribute("endP", endPage);
        request.setAttribute("tag", index); // paging tag
        request.setAttribute("index", index);
        request.setAttribute("cid", cid);
        request.setAttribute("sort", sort);
        
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
