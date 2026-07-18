package dal;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import model.Account;
import model.Cart;
import model.Item;

public class OrderDAO extends DBContext {

    public void insertOrder(Account acc, Cart cart, String address, String phone) {
        String insertOrderStr = "INSERT INTO Orders(account_id, total_money, date, shipping_address, phone) VALUES (?, ?, ?, ?, ?)";
        String insertDetailStr = "INSERT INTO OrderDetail(order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        
        try {
            connection.setAutoCommit(false); // Start transaction
            
            // 1. Insert Order
            PreparedStatement psOrder = connection.prepareStatement(insertOrderStr, PreparedStatement.RETURN_GENERATED_KEYS);
            psOrder.setInt(1, acc.getId());
            psOrder.setDouble(2, cart.getTotalMoney());
            psOrder.setDate(3, java.sql.Date.valueOf(LocalDate.now()));
            psOrder.setString(4, address);
            psOrder.setString(5, phone);
            psOrder.executeUpdate();
            
            // Get the generated order ID
            ResultSet rs = psOrder.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }
            
            // 2. Insert OrderDetails
            PreparedStatement psDetail = connection.prepareStatement(insertDetailStr);
            for (Item i : cart.getItems()) {
                psDetail.setInt(1, orderId);
                psDetail.setInt(2, i.getProduct().getId());
                psDetail.setInt(3, i.getQuantity());
                psDetail.setDouble(4, i.getPrice());
                psDetail.addBatch();
            }
            psDetail.executeBatch();
            
            connection.commit(); // Commit transaction
            
        } catch (Exception e) {
            try {
                if (connection != null) {
                    connection.rollback(); // Rollback on error
                }
            } catch (SQLException ex) {
                System.err.println("Rollback Failed: " + ex.getMessage());
            }
            System.err.println("Insert Order Error: " + e.getMessage());
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true); // Reset to default
                }
            } catch (SQLException ex) {
                System.err.println("Reset AutoCommit Failed: " + ex.getMessage());
            }
        }
    }
}
