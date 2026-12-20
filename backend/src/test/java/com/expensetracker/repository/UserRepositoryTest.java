
package com.expensetracker.repository;

import com.expensetracker.model.User;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User createUser() {

        User user = new User();

        user.setName("Repository Test User");
        user.setEmail("user-repo-test@gmail.com");
        user.setPassword("encodedPassword");

        return userRepository.save(user);
    }

    @Test
    void testSaveUser() {

        User user = createUser();

        assertNotNull(user.getId());
        assertEquals("Repository Test User", user.getName());
        assertEquals("user-repo-test@gmail.com", user.getEmail());
    }

    @Test
    void testFindByEmail() {

        createUser();

        Optional<User> result =
                userRepository.findByEmail("user-repo-test@gmail.com");

        assertTrue(result.isPresent());
        assertEquals(
                "Repository Test User",
                result.get().getName()
        );
    }

    @Test
    void testFindByEmailNotFound() {

        Optional<User> result =
                userRepository.findByEmail("unknown@gmail.com");

        assertTrue(result.isEmpty());
    }

    @Test
    void testExistsByEmail() {

        createUser();

        boolean exists =
                userRepository.existsByEmail("user-repo-test@gmail.com");

        assertTrue(exists);
    }

    @Test
    void testExistsByEmailNotFound() {

        boolean exists =
                userRepository.existsByEmail("unknown@gmail.com");

        assertFalse(exists);
    }

    @Test
    void testFindAllUsers() {

        createUser();

        assertFalse(userRepository.findAll().isEmpty());
    }

    @Test
    void testDeleteUser() {

        User user = createUser();

        Long userId = user.getId();

        userRepository.deleteById(userId);

        Optional<User> result = userRepository.findById(userId);

        assertTrue(result.isEmpty());
    }
}

