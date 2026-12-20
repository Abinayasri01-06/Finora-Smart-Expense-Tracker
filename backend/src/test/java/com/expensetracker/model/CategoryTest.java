package com.expensetracker.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    private Category category;
    private User user;

    @BeforeEach
    void setUp() {
        category = new Category();
        user = new User();
    }

    @Test
    void testSettersAndGetters() {

        category.setId(1L);
        category.setName("Food");
        category.setDescription("Food expenses");
        category.setType("EXPENSE");
        category.setUser(user);

        assertEquals(1L, category.getId());
        assertEquals("Food", category.getName());
        assertEquals("Food expenses", category.getDescription());
        assertEquals("EXPENSE", category.getType());
        assertEquals(user, category.getUser());
    }

    @Test
    void testDefaultValues() {

        Category newCategory = new Category();

        assertNull(newCategory.getId());
        assertNull(newCategory.getName());
        assertNull(newCategory.getDescription());
        assertNull(newCategory.getType());
        assertNull(newCategory.getUser());
        assertNull(newCategory.getCreatedAt());
    }

    @Test
    void testOnCreate() {

        LocalDateTime before = LocalDateTime.now();

        category.onCreate();

        LocalDateTime after = LocalDateTime.now();

        assertNotNull(category.getCreatedAt());

        assertFalse(category.getCreatedAt().isBefore(before));
        assertFalse(category.getCreatedAt().isAfter(after));
    }
}
