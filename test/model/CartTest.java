package model;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class CartTest {

    private Cart cart;
    private Product p1;
    private Product p2;

    @Before
    public void setUp() {
        cart = new Cart();
        
        // Setup mock products
        p1 = new Product();
        p1.setId(1);
        p1.setName("Test Watch 1");
        p1.setPrice(1000000);
        p1.setOriginalPrice(1200000);

        p2 = new Product();
        p2.setId(2);
        p2.setName("Test Watch 2");
        p2.setPrice(3000000);
        p2.setOriginalPrice(3500000);
    }

    @Test
    public void testAddItemNew() {
        Item item = new Item(p1, 2, p1.getPrice());
        cart.addItem(item);
        
        assertEquals("Cart should have 1 item type", 1, cart.getItems().size());
        assertEquals("Quantity should be 2", 2, cart.getQuantityById(p1.getId()));
    }

    @Test
    public void testAddItemExisting() {
        cart.addItem(new Item(p1, 1, p1.getPrice()));
        cart.addItem(new Item(p1, 2, p1.getPrice())); // Add 2 more
        
        assertEquals("Cart should still have 1 item type", 1, cart.getItems().size());
        assertEquals("Total quantity for product 1 should be 3", 3, cart.getQuantityById(p1.getId()));
    }

    @Test
    public void testRemoveItem() {
        cart.addItem(new Item(p1, 1, p1.getPrice()));
        cart.addItem(new Item(p2, 1, p2.getPrice()));
        
        assertEquals(2, cart.getItems().size());
        
        cart.removeItem(p1.getId());
        
        assertEquals("Cart should have 1 item left", 1, cart.getItems().size());
        assertNull("Item with p1 ID should not be found", cart.getItems().stream().filter(i -> i.getProduct().getId() == p1.getId()).findFirst().orElse(null));
    }

    @Test
    public void testGetTotalMoneyWithoutDiscount() {
        cart.addItem(new Item(p1, 2, p1.getPrice())); // 2 * 1,000,000 = 2,000,000
        cart.addItem(new Item(p2, 1, p2.getPrice())); // 1 * 3,000,000 = 3,000,000
        
        double expected = 5000000.0;
        assertEquals(expected, cart.getTotalMoney(), 0.001);
    }
    
    @Test
    public void testGetTotalMoneyWithCouponDiscount() {
        cart.addItem(new Item(p1, 2, p1.getPrice())); // 2 * 1,000,000 = 2,000,000
        cart.addItem(new Item(p2, 1, p2.getPrice())); // 1 * 3,000,000 = 3,000,000
        
        cart.setAdditionalDiscount(500000); // 500k discount
        double expected = 4500000.0;
        
        assertEquals(expected, cart.getTotalMoney(), 0.001);
    }
    
    @Test
    public void testGetTotalMoneyPreventNegative() {
        cart.addItem(new Item(p1, 1, p1.getPrice())); // 1,000,000
        cart.setAdditionalDiscount(1500000); // 1.5 mil discount
        
        assertEquals("Total money shouldn't go below 0", 0.0, cart.getTotalMoney(), 0.001);
    }

    @Test
    public void testGetTotalOriginalMoney() {
        cart.addItem(new Item(p1, 2, p1.getPrice())); // Original: 2 * 1,200,000 = 2,400,000
        cart.addItem(new Item(p2, 1, p2.getPrice())); // Original: 1 * 3,500,000 = 3,500,000
        
        double expected = 5900000.0;
        assertEquals(expected, cart.getTotalOriginalMoney(), 0.001);
    }

    @Test
    public void testGetTotalDiscount() {
        cart.addItem(new Item(p1, 2, p1.getPrice())); // Original: 2.4m, Sale: 2m
        cart.addItem(new Item(p2, 1, p2.getPrice())); // Original: 3.5m, Sale: 3m
        
        // Without additional discount, total discount is: 5.9m - 5m = 900k
        assertEquals(900000.0, cart.getTotalDiscount(), 0.001);
        
        // Add coupon
        cart.setAdditionalDiscount(100000); // 100k
        // Now total money is 4.9m. So total discount = 5.9m - 4.9m = 1m
        assertEquals(1000000.0, cart.getTotalDiscount(), 0.001);
    }
}
