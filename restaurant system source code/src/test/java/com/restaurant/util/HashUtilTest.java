package com.restaurant.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class HashUtilTest {

    @Test
    public void testHashPassword() {
        String password = "admin";
        String hashed = HashUtil.hashPassword(password);
        
        assertNotNull(hashed);
        assertEquals(64, hashed.length()); // SHA-256 is 64 characters hex
        
        // Hashing again should yield the same result
        String hashed2 = HashUtil.hashPassword(password);
        assertEquals(hashed, hashed2);
        
        // Different input should yield different hash
        String hashedOther = HashUtil.hashPassword("student");
        assertNotEquals(hashed, hashedOther);
    }
}
