package dal;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import model.Newsletter;

public class NewsletterJPADAO {

    public boolean subscribe(String email) {
        EntityManager em = JPAContext.getEntityManagerFactory().createEntityManager();
        try {
            // Check if already subscribed
            Long count = em.createQuery("SELECT COUNT(n) FROM Newsletter n WHERE n.email = :email", Long.class)
                    .setParameter("email", email)
                    .getSingleResult();

            if (count > 0) {
                return false;
            }

            em.getTransaction().begin();
            em.persist(new Newsletter(email));
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    public List<Newsletter> getAllNewsletters() {
        EntityManager em = JPAContext.getEntityManagerFactory().createEntityManager();
        try {
            return em.createQuery("SELECT n FROM Newsletter n", Newsletter.class).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            em.close();
        }
    }
}
