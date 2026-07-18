package dal;

import java.util.ArrayList;
import java.util.List;
import model.Category;

public class CategoryDAO extends DAO {

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String query = "select * from Category";
        try {
            ps = connection.prepareStatement(query);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Category(rs.getInt("id"),
                        rs.getString("name")));
            }
        } catch (Exception e) {
            System.err.println("Get Categories Error: " + e.getMessage());
        }
        return list;
    }
}
