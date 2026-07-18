package dal;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Product;
import model.Wishlist;

public class WishlistDAO extends DAO {

    public List<Wishlist> getWishlistByAccountId(int accountId) {
        List<Wishlist> list = new ArrayList<>();
        String query = "SELECT w.*, p.name, p.brand, p.price, p.original_price, p.image_url, p.description, p.machine_type, p.material, p.category_id " +
                       "FROM Wishlist w JOIN Product p ON w.product_id = p.id " +
                       "WHERE w.account_id = ? ORDER BY w.added_date DESC";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, accountId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Wishlist w = new Wishlist();
                w.setId(rs.getInt("id"));
                w.setAccountId(rs.getInt("account_id"));
                w.setProductId(rs.getInt("product_id"));
                w.setAddedDate(rs.getTimestamp("added_date"));
                
                Product p = new Product(
                    rs.getInt("product_id"),
                    rs.getString("name"),
                    rs.getString("brand"),
                    rs.getDouble("price"),
                    rs.getDouble("original_price"),
                    rs.getString("description"),
                    rs.getString("image_url"),
                    rs.getString("machine_type"),
                    rs.getString("material"),
                    rs.getInt("category_id")
                );
                w.setProduct(p);
                list.add(w);
            }
        } catch (SQLException e) {
            System.err.println("Error in getWishlistByAccountId: " + e.getMessage());
        }
        return list;
    }

    public boolean isInWishlist(int accountId, int productId) {
        String query = "SELECT * FROM Wishlist WHERE account_id = ? AND product_id = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, accountId);
            ps.setInt(2, productId);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Error in isInWishlist: " + e.getMessage());
        }
        return false;
    }

    public boolean addToWishlist(int accountId, int productId) {
        String query = "INSERT INTO Wishlist (account_id, product_id) VALUES (?, ?)";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, accountId);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error in addToWishlist: " + e.getMessage());
            return false;
        }
    }

    public void removeFromWishlist(int accountId, int productId) {
        String query = "DELETE FROM Wishlist WHERE account_id = ? AND product_id = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, accountId);
            ps.setInt(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error in removeFromWishlist: " + e.getMessage());
        }
    }
    
    public List<Integer> getWishlistProductIds(int accountId) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT product_id FROM Wishlist WHERE account_id = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, accountId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getInt("product_id"));
            }
        } catch (SQLException e) {
            System.err.println("Error in getWishlistProductIds: " + e.getMessage());
        }
        return list;
    }
}
