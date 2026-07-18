package dal;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class JPAContext {
    private static EntityManagerFactory emf;

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            try {
                Map<String, Object> overrides = new HashMap<>();
                Properties props = DBContext.loadDbProperties();
                overrides.put("jakarta.persistence.jdbc.url", props.getProperty("db.url"));
                overrides.put("jakarta.persistence.jdbc.user", props.getProperty("db.user"));
                overrides.put("jakarta.persistence.jdbc.password", props.getProperty("db.password"));
                emf = Persistence.createEntityManagerFactory("ShopWatchPU", overrides);
            } catch (Exception e) {
                System.err.println("ERROR INITIALIZING JPA: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return emf;
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
