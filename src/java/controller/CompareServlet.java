package controller;

import dal.ProductDAO;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Product;

@WebServlet(name = "CompareServlet", urlPatterns = {"/compare"})
public class CompareServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        List<Product> compareList = (List<Product>) session.getAttribute("compareList");
        
        if (compareList == null) {
            compareList = new ArrayList<>();
        }

        if (action == null || action.equals("view")) {
            request.setAttribute("compareList", compareList);
            request.getRequestDispatcher("compare.jsp").forward(request, response);
            return;
        }

        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        if (action.equals("add")) {
            try {
                int pid = Integer.parseInt(request.getParameter("pid"));
                
                // Check if already in list
                boolean exists = false;
                for (Product p : compareList) {
                    if (p.getId() == pid) {
                        exists = true;
                        break;
                    }
                }

                if (exists) {
                    out.print("{\"status\":\"info\", \"message\":\"Product already in comparison list\"}");
                } else if (compareList.size() >= 4) {
                    out.print("{\"status\":\"error\", \"message\":\"Maximum 4 products for comparison\"}");
                } else {
                    ProductDAO dao = new ProductDAO();
                    Product p = dao.getAllProducts().stream()
                            .filter(prod -> prod.getId() == pid)
                            .findFirst().orElse(null);
                    
                    if (p != null) {
                        compareList.add(p);
                        session.setAttribute("compareList", compareList);
                        out.print("{\"status\":\"added\", \"message\":\"Added to comparison\", \"count\":" + compareList.size() + "}");
                    } else {
                        out.print("{\"status\":\"error\", \"message\":\"Product not found\"}");
                    }
                }
            } catch (Exception e) {
                out.print("{\"status\":\"error\", \"message\":\"Invalid product ID\"}");
            }
        } else if (action.equals("remove")) {
            try {
                int pid = Integer.parseInt(request.getParameter("pid"));
                compareList.removeIf(p -> p.getId() == pid);
                session.setAttribute("compareList", compareList);
                out.print("{\"status\":\"removed\", \"message\":\"Removed from comparison\", \"count\":" + compareList.size() + "}");
            } catch (Exception e) {
                out.print("{\"status\":\"error\", \"message\":\"Invalid product ID\"}");
            }
        } else if (action.equals("clear")) {
            compareList.clear();
            session.setAttribute("compareList", compareList);
            out.print("{\"status\":\"cleared\", \"message\":\"Comparison list cleared\"}");
        }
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
