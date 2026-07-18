package controller;

import dal.ProductDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Account;
import model.Product;

@WebServlet(name = "EditProductServlet", urlPatterns = {"/editProduct"})
public class EditProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("acc");
        if (acc == null || !acc.isAdmin()) {
            response.sendRedirect("home");
            return;
        }

        int id = Integer.parseInt(request.getParameter("id"));
        ProductDAO dao = new ProductDAO();
        Product p = dao.getProductById(id);
        
        request.setAttribute("product", p);
        request.getRequestDispatcher("ProductForm.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("acc");
        if (acc == null || !acc.isAdmin()) {
            response.sendRedirect("home");
            return;
        }

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String name = request.getParameter("name");
            String brand = request.getParameter("brand");
            
            // Handle potentially weird number formats
            double price = 0;
            String priceStr = request.getParameter("price");
            if (priceStr == null || priceStr.trim().isEmpty()) {
                priceStr = request.getParameter("price_mobile");
            }
            if (priceStr != null && !priceStr.trim().isEmpty()) {
                price = Double.parseDouble(priceStr.replace(",", ""));
            }

            double originalPrice = Double.parseDouble(request.getParameter("originalPrice").replace(",", ""));
            String description = request.getParameter("description");
            String imageUrl = request.getParameter("imageUrl");
            String machineType = request.getParameter("machineType");
            String material = request.getParameter("material");
            int categoryId = Integer.parseInt(request.getParameter("categoryId"));

            Product p = new Product(id, name, brand, price, originalPrice, description, imageUrl, machineType, material, categoryId);
            ProductDAO dao = new ProductDAO();
            dao.updateProduct(p);
            
            request.setAttribute("success", "Product updated successfully!");
            request.getRequestDispatcher("adminDashboard").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Error updating product: " + e.getMessage());
            request.getRequestDispatcher("adminDashboard").forward(request, response);
        }
    }
}
