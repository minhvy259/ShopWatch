package controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import model.Account;
import model.Cart;
import model.Item;
import model.Product;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

public class CheckoutServletTest {

    private CheckoutServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @Before
    public void setUp() {
        servlet = new CheckoutServlet();
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        session = Mockito.mock(HttpSession.class);
        dispatcher = Mockito.mock(RequestDispatcher.class);

        // Common mock setup
        Mockito.when(request.getSession()).thenReturn(session);
        Mockito.when(request.getRequestDispatcher("Checkout.jsp")).thenReturn(dispatcher);
    }

    @Test
    public void testDoGet_NotLoggedIn_RedirectsToLogin() throws Exception {
        // Arrange
        Mockito.when(session.getAttribute("acc")).thenReturn(null);
        Mockito.when(session.getAttribute("cart")).thenReturn(null);

        // Act
        servlet.doGet(request, response);

        // Assert
        Mockito.verify(response).sendRedirect("login");
    }

    @Test
    public void testDoGet_EmptyCart_RedirectsToCart() throws Exception {
        // Arrange
        Account mockAcc = new Account();
        Cart mockCart = new Cart(); // Empty cart
        
        Mockito.when(session.getAttribute("acc")).thenReturn(mockAcc);
        Mockito.when(session.getAttribute("cart")).thenReturn(mockCart);

        // Act
        servlet.doGet(request, response);

        // Assert
        Mockito.verify(response).sendRedirect("cart");
    }

    @Test
    public void testDoGet_ValidCart_ForwardsToCheckout() throws Exception {
        // Arrange
        Account mockAcc = new Account();
        Cart mockCart = new Cart(); 
        
        // Add 1 item to make it non-empty
        Product p = new Product();
        p.setId(1);
        mockCart.addItem(new Item(p, 1, 100));
        
        Mockito.when(session.getAttribute("acc")).thenReturn(mockAcc);
        Mockito.when(session.getAttribute("cart")).thenReturn(mockCart);

        // Act
        servlet.doGet(request, response);

        // Assert
        Mockito.verify(dispatcher).forward(request, response);
    }
}
