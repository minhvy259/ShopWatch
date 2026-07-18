package model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ProductTest {

    @Test
    public void testEmptyConstructor() {
        Product p = new Product();
        assertEquals(0, p.getId());
        assertNull(p.getName());
    }

    @Test
    public void testFullConstructorAndGetters() {
        Product p = new Product(1, "Rolex", "BrandRolex", 500.0, 600.0, "Desc", "img.png", "Automatic", "Steel", 10);
        
        assertEquals(1, p.getId());
        assertEquals("Rolex", p.getName());
        assertEquals("BrandRolex", p.getBrand());
        assertEquals(500.0, p.getPrice(), 0.001);
        assertEquals(600.0, p.getOriginalPrice(), 0.001);
        assertEquals("Desc", p.getDescription());
        assertEquals("img.png", p.getImageUrl());
        assertEquals("Automatic", p.getMachineType());
        assertEquals("Steel", p.getMaterial());
        assertEquals(10, p.getCategoryId());
    }

    @Test
    public void testSetters() {
        Product p = new Product();
        p.setId(2);
        p.setName("Omega");
        p.setBrand("BrandOmega");
        p.setPrice(100.0);
        p.setOriginalPrice(150.0);
        p.setDescription("Omega Desc");
        p.setImageUrl("omega.png");
        p.setMachineType("Quartz");
        p.setMaterial("Leather");
        p.setCategoryId(5);
        
        Category cat = new Category(5, "TestCat");
        p.setCategory(cat);
        
        assertEquals(2, p.getId());
        assertEquals("Omega", p.getName());
        assertEquals("BrandOmega", p.getBrand());
        assertEquals(100.0, p.getPrice(), 0.001);
        assertEquals("Quartz", p.getMachineType());
        assertEquals("Leather", p.getMaterial());
        assertEquals(5, p.getCategoryId());
        assertEquals(cat, p.getCategory());
    }
    
    @Test
    public void testGetDiscountPercentage() {
        Product p = new Product();
        p.setPrice(80.0);
        p.setOriginalPrice(100.0);
        
        assertEquals(20, p.getDiscountPercentage());
        
        // No discount
        p.setPrice(100.0);
        assertEquals(0, p.getDiscountPercentage());
    }
}
