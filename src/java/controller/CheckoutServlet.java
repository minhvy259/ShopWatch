package controller;

import dal.OrderDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Account;
import model.Cart;

@WebServlet(name = "CheckoutServlet", urlPatterns = {"/checkout"})
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("acc");
        Cart cart = (Cart) session.getAttribute("cart");

        if (acc == null) {
            response.sendRedirect("login");
            return;
        }

        if (cart == null || cart.getItems().isEmpty()) {
            response.sendRedirect("cart"); // Prevent checkout of empty cart
            return;
        }

        request.getRequestDispatcher("Checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("acc");
        Cart cart = (Cart) session.getAttribute("cart");

        if (acc == null) {
            response.sendRedirect("login");
            return;
        }
        
        if (cart == null || cart.getItems().isEmpty()) {
            response.sendRedirect("cart");
            return;
        }

        String address = request.getParameter("address");
        String phone = request.getParameter("phone");
        String paymentType = request.getParameter("paymentType");

        OrderDAO dao = new OrderDAO();
        dao.insertOrder(acc, cart, address, phone);

        // Get total amount before clearing cart
        int totalAmount = (int) cart.getTotalMoney();

        // Clear cart after successful checkout processing
        session.removeAttribute("cart");
        
        if ("qr".equals(paymentType)) {
            // Generate a unique order code using timestamp for the bank transfer memo
            String orderCode = "SW" + System.currentTimeMillis();
            request.setAttribute("orderCode", orderCode);
            request.setAttribute("totalAmount", totalAmount);
            request.getRequestDispatcher("payment_qr.jsp").forward(request, response);
        } else {
            request.setAttribute("success", "Your order has been placed successfully!");
            request.getRequestDispatcher("Checkout.jsp").forward(request, response);
        }
    }
}
