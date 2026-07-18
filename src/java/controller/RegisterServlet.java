package controller;

import dal.AccountDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Account;

@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        request.getRequestDispatcher("Register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        String user = request.getParameter("user");
        String pass = request.getParameter("pass");
        String repass = request.getParameter("repass");

        if (!pass.equals(repass)) {
            request.setAttribute("mess", "Passwords do not match");
            request.getRequestDispatcher("Register.jsp").forward(request, response);
        } else {
            AccountDAO dao = new AccountDAO();
            Account a = dao.checkAccountExist(user);
            if (a == null) {
                // dsnt exist, register
                dao.signup(user, pass);
                response.sendRedirect("login");
            } else {
                request.setAttribute("mess", "Username already exists");
                request.getRequestDispatcher("Register.jsp").forward(request, response);
            }
        }
    }
}
