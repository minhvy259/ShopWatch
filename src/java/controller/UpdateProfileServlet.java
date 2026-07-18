package controller;

import dal.AccountDAO;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Account;

@WebServlet(name = "UpdateProfileServlet", urlPatterns = {"/updateProfile"})
public class UpdateProfileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("acc");
        
        if (acc == null) {
            response.sendRedirect("login");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        request.getRequestDispatcher("UpdateProfile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        request.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession();
        Account acc = (Account) session.getAttribute("acc");
        
        if (acc == null) {
            response.sendRedirect("login");
            return;
        }

        String user = request.getParameter("user");
        String pass = request.getParameter("pass");
        String repass = request.getParameter("repass");

        if (!pass.equals(repass)) {
            request.setAttribute("mess", "Passwords do not match!");
            request.getRequestDispatcher("UpdateProfile.jsp").forward(request, response);
            return;
        }

        AccountDAO dao = new AccountDAO();
        // Check if the new username is already taken by someone else
        Account existingAcc = dao.checkAccountExist(user);
        if (existingAcc != null && existingAcc.getId() != acc.getId()) {
            request.setAttribute("mess", "Username already exists! Please choose another.");
            request.getRequestDispatcher("UpdateProfile.jsp").forward(request, response);
            return;
        }

        // Update the account
        dao.updateAccount(acc.getId(), user, pass);
        
        // Update session
        acc.setUsername(user);
        acc.setPassword(pass);
        session.setAttribute("acc", acc);
        
        request.setAttribute("success", "Profile updated successfully!");
        request.getRequestDispatcher("UpdateProfile.jsp").forward(request, response);
    }
}
