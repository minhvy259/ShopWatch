package dal;

import model.Account;

public class AccountDAO extends DAO {

    public Account login(String user, String pass) {
        String query = "select * from Account where username = ? and password = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, user);
            ps.setString(2, pass);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new Account(rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getBoolean("is_admin"));
            }
        } catch (Exception e) {
            System.err.println("Login Error: " + e.getMessage());
        }
        return null;
    }

    public Account checkAccountExist(String user) {
        String query = "select * from Account where username = ?";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, user);
            rs = ps.executeQuery();
            if (rs.next()) {
                return new Account(rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getBoolean("is_admin"));
            }
        } catch (Exception e) {
            System.err.println("Check Account Error: " + e.getMessage());
        }
        return null;
    }

    public void signup(String user, String pass) {
        String query = "insert into Account(username, password, is_admin) values(?,?,0)";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, user);
            ps.setString(2, pass);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Signup Error: " + e.getMessage());
        }
    }
    public void updateAccount(int id, String user, String pass) {
        String query = "update Account set username=?, password=? where id=?";
        try {
            ps = connection.prepareStatement(query);
            ps.setString(1, user);
            ps.setString(2, pass);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Update Account Error: " + e.getMessage());
        }
    }
}
