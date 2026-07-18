package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.Account;

@WebFilter(filterName = "AuthenticationFilter", urlPatterns = {
    "/adminDashboard", "/addProduct", "/editProduct", "/deleteProduct", "/checkout", "/cart"
})
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        String loginURI = httpRequest.getContextPath() + "/login";
        String uri = httpRequest.getRequestURI();

        Account acc = (session != null) ? (Account) session.getAttribute("acc") : null;

        boolean isLoggedIn = (acc != null);
        boolean isAdminPath = uri.contains("adminDashboard") || uri.contains("Product");

        if (!isLoggedIn) {
            // User is not logged in, redirect to login page
            httpResponse.sendRedirect(loginURI);
        } else {
            // User is logged in, check role for admin paths
            if (isAdminPath && !acc.isAdmin()) {
                // Not an admin but trying to access admin pages
                httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: You do not have permission to view this page.");
            } else {
                // Authorized
                chain.doFilter(request, response);
            }
        }
    }

    @Override
    public void destroy() {
    }
}
