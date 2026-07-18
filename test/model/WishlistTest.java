package model;

import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.*;

public class WishlistTest {

    @Test
    public void testEmptyConstructor() {
        Wishlist w = new Wishlist();
        assertEquals(0, w.getId());
    }

    @Test
    public void testFullConstructorAndGetters() {
        Date now = new Date();
        Wishlist w = new Wishlist(1, 2, 3, now);
        
        assertEquals(1, w.getId());
        assertEquals(2, w.getAccountId());
        assertEquals(3, w.getProductId());
        assertEquals(now, w.getAddedDate());
    }

    @Test
    public void testSetters() {
        Wishlist w = new Wishlist();
        Date now = new Date();
        Product p = new Product();
        p.setId(3);
        
        w.setId(5);
        w.setAccountId(2);
        w.setProductId(3);
        w.setAddedDate(now);
        w.setProduct(p);
        
        assertEquals(5, w.getId());
        assertEquals(2, w.getAccountId());
        assertEquals(3, w.getProductId());
        assertEquals(now, w.getAddedDate());
        assertEquals(p, w.getProduct());
    }
}
