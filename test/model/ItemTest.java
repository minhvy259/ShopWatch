package model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ItemTest {

    @Test
    public void testEmptyConstructor() {
        Item item = new Item();
        assertNull(item.getProduct());
        assertEquals(0, item.getQuantity());
    }

    @Test
    public void testFullConstructorAndGetters() {
        Product p = new Product();
        p.setId(1);
        Item item = new Item(p, 5, 1000.0);
        
        assertNotNull(item.getProduct());
        assertEquals(1, item.getProduct().getId());
        assertEquals(5, item.getQuantity());
        assertEquals(1000.0, item.getPrice(), 0.001);
    }

    @Test
    public void testSetters() {
        Item item = new Item();
        Product p = new Product();
        p.setId(2);
        
        item.setProduct(p);
        item.setQuantity(10);
        item.setPrice(500.0);

        assertEquals(2, item.getProduct().getId());
        assertEquals(10, item.getQuantity());
        assertEquals(500.0, item.getPrice(), 0.001);
    }
}
