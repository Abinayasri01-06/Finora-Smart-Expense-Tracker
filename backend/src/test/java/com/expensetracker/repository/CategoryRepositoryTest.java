
package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.User;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class CategoryRepositoryTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    private User createUser() {

        User user = new User();

        user.setName("Category Test User");
        user.setEmail("categorytest@gmail.com");
        user.setPassword("encodedPassword");

        return userRepository.save(user);
    }

    private Category createCategory(User user) {

        Category category = new Category();

        category.setName("Food");
        category.setDescription("Food expenses");
        category.setType("EXPENSE");
        category.setUser(user);

        return categoryRepository.save(category);
    }

    @Test
    void testSaveCategory() {

        User user = createUser();

        Category category = createCategory(user);

        assertNotNull(category.getId());
        assertEquals("Food", category.getName());
        assertEquals("Food expenses", category.getDescription());
        assertEquals("EXPENSE", category.getType());
    }

    @Test
    void testFindByUser() {

        User user = createUser();

        createCategory(user);

        List<Category> categories =
                categoryRepository.findByUser(user);

        assertEquals(1, categories.size());
        assertEquals("Food", categories.get(0).getName());
    }

    @Test
    void testFindByIdAndUser() {

        User user = createUser();

        Category category = createCategory(user);

        Optional<Category> result =
                categoryRepository.findByIdAndUser(
                        category.getId(), user
                );

        assertTrue(result.isPresent());
        assertEquals(category.getId(), result.get().getId());
    }

    @Test
    void testFindByIdAndWrongUser() {

        User user1 = createUser();

        User user2 = new User();
        user2.setName("Another User");
        user2.setEmail("anothercategory@gmail.com");
        user2.setPassword("encodedPassword");
        userRepository.save(user2);

        Category category = createCategory(user1);

        Optional<Category> result =
                categoryRepository.findByIdAndUser(
                        category.getId(), user2
                );

        assertTrue(result.isEmpty());
    }

    @Test
    void testExistsByNameAndUser() {

        User user = createUser();

        createCategory(user);

        boolean exists =
                categoryRepository.existsByNameAndUser(
                        "Food", user
                );

        assertTrue(exists);
    }

    @Test
    void testExistsByDifferentNameAndUser() {

        User user = createUser();

        createCategory(user);

        boolean exists =
                categoryRepository.existsByNameAndUser(
                        "Travel", user
                );

        assertFalse(exists);
    }
}
