package model;

import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;

public class NewsletterTest {

    @Test
    public void testEmptyConstructor() {
        Newsletter n = new Newsletter();
        assertNull(n.getEmail());
        assertEquals(0, n.getId());
        assertNotNull(n.getSubscribedAt()); // initialized by default
    }

    @Test
    public void testConstructorWithEmail() {
        Newsletter n = new Newsletter("test@shop.com");
        assertEquals("test@shop.com", n.getEmail());
    }

    @Test
    public void testSetters() {
        Newsletter n = new Newsletter();
        n.setId(5);
        n.setEmail("demo@shop.com");
        Date date = new Date();
        n.setSubscribedAt(date);
        
        assertEquals(5, n.getId());
        assertEquals("demo@shop.com", n.getEmail());
        assertEquals(date, n.getSubscribedAt());
    }
}
