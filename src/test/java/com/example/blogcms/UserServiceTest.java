package com.example.blogcms;

import com.example.blogcms.entity.User;
import com.example.blogcms.service.UserService;
import com.example.blogcms.util.CsvUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.DigestUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class UserServiceTest {

    @Autowired
    private UserService userService;

    private static final String TEST_USER = "testuser";
    private static final String TEST_PASSWORD = "password123";
    private static final String TEST_EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {
        cleanCsvFiles();
    }

    @AfterEach
    void tearDown() {
        cleanCsvFiles();
    }

    private void cleanCsvFiles() {
        File file = new File("data/users.csv");
        if (file.exists()) {
            file.delete();
        }
    }

    @Test
    void testRegisterSuccess() {
        User user = userService.register(TEST_USER, TEST_PASSWORD, TEST_EMAIL);
        assertNotNull(user);
        assertEquals(TEST_USER, user.getUsername());
        assertEquals(TEST_EMAIL, user.getEmail());
        assertNotNull(user.getId());
        assertNotNull(user.getCreateTime());
    }

    @Test
    void testRegisterDuplicateUsername() {
        userService.register(TEST_USER, TEST_PASSWORD, TEST_EMAIL);
        User user = userService.register(TEST_USER, "anotherpassword", "another@example.com");
        assertNull(user);
    }

    @Test
    void testLoginSuccess() {
        userService.register(TEST_USER, TEST_PASSWORD, TEST_EMAIL);
        User loggedInUser = userService.login(TEST_USER, TEST_PASSWORD);
        assertNotNull(loggedInUser);
        assertEquals(TEST_USER, loggedInUser.getUsername());
    }

    @Test
    void testLoginWrongPassword() {
        userService.register(TEST_USER, TEST_PASSWORD, TEST_EMAIL);
        User loggedInUser = userService.login(TEST_USER, "wrongpassword");
        assertNull(loggedInUser);
    }

    @Test
    void testLoginUserNotFound() {
        User loggedInUser = userService.login("nonexistent", TEST_PASSWORD);
        assertNull(loggedInUser);
    }

    @Test
    void testGetUserById() {
        User registeredUser = userService.register(TEST_USER, TEST_PASSWORD, TEST_EMAIL);
        User foundUser = userService.getUserById(registeredUser.getId());
        assertNotNull(foundUser);
        assertEquals(TEST_USER, foundUser.getUsername());
    }

    @Test
    void testGetUserByIdNotFound() {
        User foundUser = userService.getUserById(999L);
        assertNull(foundUser);
    }
}
