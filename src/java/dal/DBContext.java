package dal;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBContext {
    protected Connection connection;

    public DBContext() {
        try {
            Properties props = loadDbProperties();
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.user");
            String pass = props.getProperty("db.password");
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException | SQLException | IOException ex) {
            System.err.println("DATABASE CONNECTION FAILED: " + ex.getMessage());
            System.err.println("Verify your SQL Server credentials in db.properties (copy db.properties.example if missing)");
            Logger.getLogger(DBContext.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    static Properties loadDbProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream in = DBContext.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IOException("db.properties not found on classpath. Copy db.properties.example to db.properties and fill in your local SQL Server credentials.");
            }
            props.load(in);
        }
        return props;
    }
}
