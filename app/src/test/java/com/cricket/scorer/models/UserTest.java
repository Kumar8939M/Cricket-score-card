package com.cricket.scorer.models;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for User model.
 */
public class UserTest {

    @Test
    public void constructor_default_createsEmptyUser() {
        User user = new User();
        assertEquals(0, user.id);
        assertNull(user.email);
        assertNull(user.name);
    }

    @Test
    public void constructor_parameterized_setsFieldsCorrectly() {
        User user = new User("test@example.com", "9876543210", "John Doe");
        assertEquals("test@example.com", user.email);
        assertEquals("9876543210", user.phoneNumber);
        assertEquals("John Doe", user.name);
        assertTrue(user.createdAt > 0);
    }

    @Test
    public void user_setAllFields_fieldsArePersisted() {
        User user = new User("admin@cricket.com", "1234567890", "Admin");
        user.id = 1;
        user.password = "securePassword123";
        user.loginMethod = "email";
        user.isAdmin = true;
        user.token = "jwt-token-xyz";
        user.profileImage = "profile.png";
        user.socialProvider = null;
        user.lastLogin = System.currentTimeMillis();

        assertEquals(1, user.id);
        assertEquals("securePassword123", user.password);
        assertEquals("email", user.loginMethod);
        assertTrue(user.isAdmin);
        assertEquals("jwt-token-xyz", user.token);
        assertEquals("profile.png", user.profileImage);
        assertNull(user.socialProvider);
        assertTrue(user.lastLogin > 0);
    }

    @Test
    public void user_socialLogin_fieldsSetCorrectly() {
        User user = new User("google@gmail.com", "", "Google User");
        user.loginMethod = "social";
        user.socialProvider = "google";

        assertEquals("social", user.loginMethod);
        assertEquals("google", user.socialProvider);
    }
}

