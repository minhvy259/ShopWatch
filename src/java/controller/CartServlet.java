package controller;

import dal.ProductDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Cart;
import model.Item;
import model.Product;

@WebServlet(name = "CartServlet", urlPatterns = {"/cart"})
public class CartServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
        }

        if (action != null) {
            ProductDAO pDao = new ProductDAO();
            try {
                if (action.equals("add")) {
                    String pidRaw = request.getParameter("pid");
                    if (pidRaw != null) {
                        int id = Integer.parseInt(pidRaw);
                        Product p = pDao.getProductById(id);
                        if (p != null) {
                            Item t = new Item(p, 1, p.getPrice());
                            cart.addItem(t);
                        }
                    }
                } else if (action.equals("remove")) {
                    String pidRaw = request.getParameter("pid");
                    if (pidRaw != null) {
                        int id = Integer.parseInt(pidRaw);
                        cart.removeItem(id);
                    }
                } else if (action.equals("update")) {
                    String pidRaw = request.getParameter("pid");
                    String qRaw = request.getParameter("quantity");
                    if (pidRaw != null && qRaw != null) {
                        int id = Integer.parseInt(pidRaw);
                        int quantity = Integer.parseInt(qRaw);
                        Product p = pDao.getProductById(id);
                        if (p != null) {
                            cart.removeItem(id);
                            if (quantity > 0) {
                                Item t = new Item(p, quantity, p.getPrice());
                                cart.addItem(t);
                            }
                        }
                    }
                } else if (action.equals("applyCoupon")) {
                    String code = request.getParameter("couponCode");
                    if (code != null) {
                        code = code.toUpperCase().trim();
                        double totalBefore = 0;
                        for (Item i : cart.getItems()) {
                            totalBefore += i.getQuantity() * i.getPrice();
                        }
                        
                        if (code.equals("SUMMER20")) {
                            cart.setAdditionalDiscount(totalBefore * 0.2);
                            cart.setCouponCode(code);
                        } else if (code.equals("WELCOME10")) {
                            cart.setAdditionalDiscount(totalBefore * 0.1);
                            cart.setCouponCode(code);
                        } else if (code.equals("ADMIN50")) {
                            cart.setAdditionalDiscount(totalBefore * 0.5);
                            cart.setCouponCode(code);
                        } else if (code.equals("LUXURY50")) {
                            cart.setAdditionalDiscount(50000); // 50k VND
                            cart.setCouponCode(code);
                        } else {
                            cart.setAdditionalDiscount(0);
                            cart.setCouponCode("");
                            request.setAttribute("couponError", "Invalid coupon code");
                        }
                    }
                }
            } catch (NumberFormatException e) {
                System.err.println("Cart action error: Invalid number format");
            }
        }

        List<Item> items = cart.getItems();
        session.setAttribute("cart", cart);
        session.setAttribute("total", cart.getTotalMoney());
        request.setAttribute("items", items);

        String ref = request.getParameter("ref");
        if ("checkout".equals(ref)) {
            // Need to save coupon error in session so it survives the redirect
            String err = (String) request.getAttribute("couponError");
            if (err != null) {
                session.setAttribute("couponError", err);
            } else {
                session.removeAttribute("couponError");
            }
            response.sendRedirect("checkout");
        } else {
            request.getRequestDispatcher("Cart.jsp").forward(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
