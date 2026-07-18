package dal;

import java.util.ArrayList;
import java.util.List;
import model.Product;

public class ProductDAO extends DAO {

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String query = "select * from Product p order by p.id desc";
        try {
            ps = connection.prepareStatement(query);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getDouble("price"),
                        rs.getDouble("original_price"),
                        rs.getString("description"),
                        rs.getString("image_url"),
                        rs.getString("machine_type"),
                        rs.getString("material"),
                        rs.getInt("category_id")));
            }
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR in ProductDAO.getAllProducts(): " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Database error: Could not fetch products. Check credentials and table existence.", e);
        }
        return list;
    }

    public List<Product> getProductsByCategoryId(int categoryId) {
        List<Product> list = new ArrayList<>();
        String query = "select * from Product where category_id = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, categoryId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getDouble("price"),
                        rs.getDouble("original_price"),
                        rs.getString("description"),
                        rs.getString("image_url"),
                        rs.getString("machine_type"),
                        rs.getString("material"),
                        rs.getInt("category_id")));
            }
        } catch (Exception e) {
            System.err.println("Get Products By Category Error: " + e.getMessage());
        }
        return list;
    }

    public List<Product> searchProductByName(String txtSearch) {
        List<Product> list = new ArrayList<>();
        String query;
        
        // Advanced search keywords
        if (txtSearch.equalsIgnoreCase("mechanical") || txtSearch.equalsIgnoreCase("automatic")) {
            query = "select * from Product where machine_type like ? or name like ? or brand like ?";
        } else if (txtSearch.equalsIgnoreCase("new") || txtSearch.equalsIgnoreCase("latest")) {
            query = "select top 8 * from Product order by id desc";
        } else if (txtSearch.equalsIgnoreCase("best") || txtSearch.equalsIgnoreCase("luxury")) {
            query = "select top 8 * from Product order by price desc";
        } else {
            query = "select * from Product where name like ? or brand like ? or machine_type like ? or material like ?";
        }
        
        try {
            ps = connection.prepareStatement(query);
            if (txtSearch.equalsIgnoreCase("mechanical") || txtSearch.equalsIgnoreCase("automatic")) {
                ps.setString(1, "%" + txtSearch + "%");
                ps.setString(2, "%" + txtSearch + "%");
                ps.setString(3, "%" + txtSearch + "%");
            } else if (!txtSearch.equalsIgnoreCase("new") && !txtSearch.equalsIgnoreCase("latest") && !txtSearch.equalsIgnoreCase("best") && !txtSearch.equalsIgnoreCase("luxury")) {
                ps.setString(1, "%" + txtSearch + "%");
                ps.setString(2, "%" + txtSearch + "%");
                ps.setString(3, "%" + txtSearch + "%");
                ps.setString(4, "%" + txtSearch + "%");
            }
            
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getDouble("price"),
                        rs.getDouble("original_price"),
                        rs.getString("description"),
                        rs.getString("image_url"),
                        rs.getString("machine_type"),
                        rs.getString("material"),
                        rs.getInt("category_id")));
            }
        } catch (Exception e) {
            System.err.println("Search Product Error: " + e.getMessage());
        }
        return list;
    }

    public Product getProductById(int id) {
        String query = "select * from Product where id = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getDouble("price"),
                        rs.getDouble("original_price"),
                        rs.getString("description"),
                        rs.getString("image_url"),
                        rs.getString("machine_type"),
                        rs.getString("material"),
                        rs.getInt("category_id"));
            }
        } catch (Exception e) {
            System.err.println("Get Product By ID Error: " + e.getMessage());
        }
        return null;
    }

    public void insertProduct(Product p) {
        String query = "insert into Product(name, brand, price, original_price, description, image_url, machine_type, material, category_id) values (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, p.getName());
            ps.setString(2, p.getBrand());
            ps.setDouble(3, p.getPrice());
            ps.setDouble(4, p.getOriginalPrice());
            ps.setString(5, p.getDescription());
            ps.setString(6, p.getImageUrl());
            ps.setString(7, p.getMachineType());
            ps.setString(8, p.getMaterial());
            ps.setInt(9, p.getCategoryId());
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Insert Product Error: " + e.getMessage());
        }
    }

    public void updateProduct(Product p) {
        String query = "update Product set name=?, brand=?, price=?, original_price=?, description=?, image_url=?, machine_type=?, material=?, category_id=? where id=?";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, p.getName());
            ps.setString(2, p.getBrand());
            ps.setDouble(3, p.getPrice());
            ps.setDouble(4, p.getOriginalPrice());
            ps.setString(5, p.getDescription());
            ps.setString(6, p.getImageUrl());
            ps.setString(7, p.getMachineType());
            ps.setString(8, p.getMaterial());
            ps.setInt(9, p.getCategoryId());
            ps.setInt(10, p.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Update Product Error: " + e.getMessage());
        }
    }

    public List<Product> getProductsPaging(int pageIndex, int pageSize) {
        List<Product> list = new ArrayList<>();
        String query = "SELECT * FROM Product ORDER BY id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, (pageIndex - 1) * pageSize);
            ps.setInt(2, pageSize);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getDouble("price"),
                        rs.getDouble("original_price"),
                        rs.getString("description"),
                        rs.getString("image_url"),
                        rs.getString("machine_type"),
                        rs.getString("material"),
                        rs.getInt("category_id")));
            }
        } catch (Exception e) {
            System.err.println("Paging Error: " + e.getMessage());
        }
        return list;
    }

    public List<Product> getProductsAdv(String sortBy, int cid, int pageIndex, int pageSize) {
        List<Product> list = new ArrayList<>();
        String query = "";
        
        String orderClause = "p.id DESC"; // Default: Featured
        String whereClause = (cid > 0) ? "WHERE p.category_id = ?" : "";
        String joinClause = "";
        
        switch (sortBy != null ? sortBy : "featured") {
            case "best_seller":
                joinClause = "LEFT JOIN (SELECT product_id, SUM(quantity) as sold FROM OrderDetail GROUP BY product_id) od ON p.id = od.product_id";
                orderClause = "ISNULL(od.sold, 0) DESC, p.id DESC";
                break;
            case "big_sale":
                whereClause += (whereClause.isEmpty() ? "WHERE " : " AND ") + "p.original_price > p.price";
                orderClause = "(p.original_price - p.price) / p.original_price DESC, p.id DESC";
                break;
            case "price_desc":
                orderClause = "p.price DESC, p.id DESC";
                break;
            case "price_asc":
                orderClause = "p.price ASC, p.id DESC";
                break;
            default: // featured
                orderClause = "p.id DESC";
                break;
        }

        query = "SELECT p.* FROM Product p " + joinClause + " " + whereClause + 
                " ORDER BY " + orderClause + 
                " OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";

        try {
            ps = connection.prepareStatement(query);
            int paramIdx = 1;
            if (cid > 0) {
                ps.setInt(paramIdx++, cid);
            }
            ps.setInt(paramIdx++, (pageIndex - 1) * pageSize);
            ps.setInt(paramIdx++, pageSize);
            
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("brand"),
                        rs.getDouble("price"),
                        rs.getDouble("original_price"),
                        rs.getString("description"),
                        rs.getString("image_url"),
                        rs.getString("machine_type"),
                        rs.getString("material"),
                        rs.getInt("category_id")));
            }
        } catch (Exception e) {
            System.err.println("Advanced Sorting Error: " + e.getMessage());
        }
        return list;
    }

    public int getTotalProductCountAdv(String sortBy, int cid) {
        String whereClause = (cid > 0) ? "WHERE category_id = ?" : "";
        if ("big_sale".equals(sortBy)) {
            whereClause += (whereClause.isEmpty() ? "WHERE " : " AND ") + "original_price > price";
        }
        
        String query = "SELECT COUNT(*) FROM Product " + whereClause;
        try {
            ps = connection.prepareStatement(query);
            if (cid > 0) {
                ps.setInt(1, cid);
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            System.err.println("Count Adv Error: " + e.getMessage());
        }
        return 0;
    }

    public void deleteProduct(int id) {
        String query = "delete from Product where id = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Delete Product Error: " + e.getMessage());
            throw new RuntimeException("Cannot delete product. It might be linked to existing orders.");
        }
    }
}
