package com.cricket.scorer.e2e;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.database.UserDao;
import com.cricket.scorer.models.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

/**
 * E2E Instrumented test for the full authentication flow:
 * Registration → Login → Session check → Password validation → Logout → Re-login.
 * Tests the database-level auth operations (matching AuthViewModel logic).
 */
@RunWith(AndroidJUnit4.class)
public class AuthFlowE2ETest {

    private CricketScorerDatabase database;
    private UserDao userDao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, CricketScorerDatabase.class)
                .allowMainThreadQueries()
                .build();
        userDao = database.userDao();
    }

    @After
    public void tearDown() {
        database.close();
    }

    // ==================== Registration Flow ====================

    @Test
    public void e2e_registration_newUser_succeeds() {
        // Check user doesn't exist
        User existing = userDao.getUserByEmail("newuser@test.com");
        assertNull(existing);

        // Register
        User user = new User("newuser@test.com", "9876543210", "New User");
        user.password = "password123";
        user.loginMethod = "email";
        user.isAdmin = false;
        long userId = userDao.insertUser(user);

        assertTrue(userId > 0);

        // Verify user was created
        User created = userDao.getUserById((int) userId);
        assertNotNull(created);
        assertEquals("newuser@test.com", created.email);
        assertEquals("New User", created.name);
        assertEquals("9876543210", created.phoneNumber);
        assertEquals("email", created.loginMethod);
        assertFalse(created.isAdmin);
    }

    @Test
    public void e2e_registration_duplicateEmail_detected() {
        // Register first user
        User user1 = new User("dup@test.com", "1111111111", "First User");
        user1.password = "pass1";
        userDao.insertUser(user1);

        // Try to register with same email - simulate the check
        User existing = userDao.getUserByEmail("dup@test.com");
        assertNotNull(existing);
        assertEquals("First User", existing.name);
        // In real flow, AuthViewModel would return "Email already registered" error
    }

    // ==================== Login Flow ====================

    @Test
    public void e2e_login_validCredentials_succeeds() {
        // Register
        User user = new User("login@test.com", "1234567890", "Login User");
        user.password = "securePass";
        user.loginMethod = "email";
        userDao.insertUser(user);

        // Login - check email exists
        User found = userDao.getUserByEmail("login@test.com");
        assertNotNull(found);

        // Validate password
        assertEquals("securePass", found.password);
        assertTrue("securePass".equals(found.password));

        // Update last login
        found.lastLogin = System.currentTimeMillis();
        userDao.updateUser(found);

        User updated = userDao.getUserByEmail("login@test.com");
        assertTrue(updated.lastLogin > 0);
    }

    @Test
    public void e2e_login_wrongEmail_userNotFound() {
        User found = userDao.getUserByEmail("nonexistent@test.com");
        assertNull(found);
        // In real flow, AuthViewModel would post "User not found" error
    }

    @Test
    public void e2e_login_wrongPassword_detected() {
        User user = new User("wrongpass@test.com", "5555555555", "User");
        user.password = "correctPass";
        userDao.insertUser(user);

        User found = userDao.getUserByEmail("wrongpass@test.com");
        assertNotNull(found);
        assertFalse("wrongPassword".equals(found.password));
        // In real flow, AuthViewModel would post "Invalid password" error
    }

    // ==================== Social Login Flow ====================

    @Test
    public void e2e_socialLogin_newUser_createsAccount() {
        String email = "google@gmail.com";
        User existing = userDao.getUserByEmail(email);
        assertNull(existing);

        // Create social user
        User user = new User(email, "", "Google User");
        user.socialProvider = "google";
        user.loginMethod = "social";
        user.isAdmin = false;
        long userId = userDao.insertUser(user);

        User created = userDao.getUserById((int) userId);
        assertNotNull(created);
        assertEquals("google", created.socialProvider);
        assertEquals("social", created.loginMethod);
    }

    @Test
    public void e2e_socialLogin_existingUser_updatesLastLogin() {
        // First social login
        User user = new User("social@test.com", "", "Social User");
        user.socialProvider = "facebook";
        user.loginMethod = "social";
        long userId = userDao.insertUser(user);

        // Second social login - user exists
        User existing = userDao.getUserByEmail("social@test.com");
        assertNotNull(existing);

        existing.lastLogin = System.currentTimeMillis();
        userDao.updateUser(existing);

        User updated = userDao.getUserById((int) userId);
        assertTrue(updated.lastLogin > 0);
    }

    // ==================== Admin Flow ====================

    @Test
    public void e2e_adminUser_hasAdminFlag() {
        User admin = new User("admin@cricket.com", "0000000000", "Admin");
        admin.password = "adminPass";
        admin.isAdmin = true;
        long userId = userDao.insertUser(admin);

        User retrieved = userDao.getUserById((int) userId);
        assertTrue(retrieved.isAdmin);
    }

    @Test
    public void e2e_regularUser_notAdmin() {
        User user = new User("regular@test.com", "1111111111", "Regular");
        user.password = "pass";
        user.isAdmin = false;
        long userId = userDao.insertUser(user);

        User retrieved = userDao.getUserById((int) userId);
        assertFalse(retrieved.isAdmin);
    }

    // ==================== Full Flow ====================

    @Test
    public void e2e_fullAuthFlow_registerLoginLogoutRelogin() {
        // 1. Register
        User newUser = new User("flow@test.com", "7777777777", "Flow User");
        newUser.password = "flowPass123";
        newUser.loginMethod = "email";
        newUser.isAdmin = false;
        long userId = userDao.insertUser(newUser);
        assertTrue(userId > 0);

        // 2. Login
        User loginUser = userDao.getUserByEmail("flow@test.com");
        assertNotNull(loginUser);
        assertTrue("flowPass123".equals(loginUser.password));
        loginUser.lastLogin = System.currentTimeMillis();
        userDao.updateUser(loginUser);

        // Simulate session creation (SessionManager stores userId, email, name)
        int sessionUserId = loginUser.id;
        String sessionEmail = loginUser.email;
        String sessionName = loginUser.name;

        assertEquals("flow@test.com", sessionEmail);
        assertEquals("Flow User", sessionName);

        // 3. Logout (SessionManager.logout() clears SharedPreferences)
        // After logout, session data is gone, but user record remains in DB

        // 4. Re-login
        User reloginUser = userDao.getUserByEmail("flow@test.com");
        assertNotNull(reloginUser);
        assertTrue("flowPass123".equals(reloginUser.password));
        reloginUser.lastLogin = System.currentTimeMillis();
        userDao.updateUser(reloginUser);

        // Verify user persists
        User finalUser = userDao.getUserById((int) userId);
        assertNotNull(finalUser);
        assertTrue(finalUser.lastLogin > 0);
    }

    @Test
    public void e2e_multipleUsers_getAllReturnsAll() {
        userDao.insertUser(createUser("user1@test.com", "User 1"));
        userDao.insertUser(createUser("user2@test.com", "User 2"));
        userDao.insertUser(createUser("user3@test.com", "User 3"));

        List<User> allUsers = userDao.getAllUsers();
        assertEquals(3, allUsers.size());

        int count = userDao.getUserCount();
        assertEquals(3, count);
    }

    private User createUser(String email, String name) {
        User user = new User(email, "1234567890", name);
        user.password = "pass123";
        user.loginMethod = "email";
        return user;
    }
}

