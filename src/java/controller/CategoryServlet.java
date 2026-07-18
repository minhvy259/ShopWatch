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

@WebServlet(name = "CategoryServlet", urlPatterns = {"/category"})
public class CategoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        
        String cateID = request.getParameter("cid");
        int cid = Integer.parseInt(cateID);
        
        String indexPage = request.getParameter("index");
        if (indexPage == null) indexPage = "1";
        int index = Integer.parseInt(indexPage);
        int pageSize = 8;

        String sort = request.getParameter("sort");
        if (sort == null) sort = "featured";
        
        ProductDAO pDao = new ProductDAO();
        CategoryDAO cDao = new CategoryDAO();
        
        int total = pDao.getTotalProductCountAdv(sort, cid);
        int endPage = total / pageSize;
        if (total % pageSize != 0) endPage++;
        
        List<Product> listP = pDao.getProductsAdv(sort, cid, index, pageSize);
        List<Category> listC = cDao.getAllCategories();
        
        request.setAttribute("listP", listP);
        request.setAttribute("listC", listC);
        request.setAttribute("endP", endPage);
        request.setAttribute("tag", index); // paging highlighting
        request.setAttribute("activeCID", cid); // category highlighting
        request.setAttribute("cid", cid);
        request.setAttribute("index", index);
        request.setAttribute("sort", sort);
        
        // Fetch wishlist IDs if user is logged in
        HttpSession session = request.getSession();
        model.Account acc = (model.Account) session.getAttribute("acc");
        if (acc != null) {
            dal.WishlistDAO wDao = new dal.WishlistDAO();
            request.setAttribute("wishlistIds", wDao.getWishlistProductIds(acc.getId()));
        }
        
        request.getRequestDispatcher("index.jsp").forward(request, response);
    }
}
