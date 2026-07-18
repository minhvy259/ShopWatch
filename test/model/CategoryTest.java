package model;

import org.junit.Test;
import static org.junit.Assert.*;

public class CategoryTest {

    @Test
    public void testEmptyConstructor() {
        Category cat = new Category();
        assertEquals(0, cat.getId());
        assertNull(cat.getName());
    }

    @Test
    public void testFullConstructorAndGetters() {
        Category cat = new Category(1, "Men's Watches");
        assertEquals(1, cat.getId());
        assertEquals("Men's Watches", cat.getName());
    }

    @Test
    public void testSetters() {
        Category cat = new Category();
        cat.setId(2);
        cat.setName("Women's Watches");

        assertEquals(2, cat.getId());
        assertEquals("Women's Watches", cat.getName());
    }
}
