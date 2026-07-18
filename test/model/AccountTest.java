package model;

import org.junit.Test;
import static org.junit.Assert.*;

public class AccountTest {

    @Test
    public void testEmptyConstructor() {
        Account acc = new Account();
        assertNull(acc.getUsername());
        assertFalse(acc.isAdmin());
    }

    @Test
    public void testFullConstructorAndGetters() {
        Account acc = new Account(1, "admin", "123", true);
        assertEquals(1, acc.getId());
        assertEquals("admin", acc.getUsername());
        assertEquals("123", acc.getPassword());
        assertTrue(acc.isAdmin());
    }

    @Test
    public void testSetters() {
        Account acc = new Account();
        acc.setId(2);
        acc.setUsername("user2");
        acc.setPassword("pass2");
        acc.setAdmin(false);

        assertEquals(2, acc.getId());
        assertEquals("user2", acc.getUsername());
        assertEquals("pass2", acc.getPassword());
        assertFalse(acc.isAdmin());
    }
}
