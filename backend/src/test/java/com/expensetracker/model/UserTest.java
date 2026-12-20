package com.expensetracker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
    }

    @Test
    void testSettersAndGetters() {

        user.setId(1L);
        user.setName("Arun");
        user.setEmail("arun@gmail.com");
        user.setPassword("encodedPassword123");

        assertEquals(1L, user.getId());
        assertEquals("Arun", user.getName());
        assertEquals("arun@gmail.com", user.getEmail());
        assertEquals("encodedPassword123", user.getPassword());
    }

    @Test
    void testDefaultValues() {

        User newUser = new User();

        assertNull(newUser.getId());
        assertNull(newUser.getName());
        assertNull(newUser.getEmail());
        assertNull(newUser.getPassword());
        assertNull(newUser.getCreatedAt());
    }

    @Test
    void testOnCreate() {

        LocalDateTime before = LocalDateTime.now();

        user.onCreate();

        LocalDateTime after = LocalDateTime.now();

        assertNotNull(user.getCreatedAt());

        assertFalse(user.getCreatedAt().isBefore(before));
        assertFalse(user.getCreatedAt().isAfter(after));
    }
}