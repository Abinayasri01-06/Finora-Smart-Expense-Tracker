package com.expensetracker.service;

import com.expensetracker.dto.CategoryRequest;
import com.expensetracker.dto.CategoryResponse;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private User user;

    @InjectMocks
    private CategoryService categoryService;

    @BeforeEach
    void setUp() {

        lenient().when(authentication.getName())
                .thenReturn("test@gmail.com");

        lenient().when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));
    }

    private CategoryRequest createRequest() {

        CategoryRequest request = new CategoryRequest();

        request.setName("Shopping");
        request.setDescription("Shopping expenses");
        request.setType("EXPENSE");

        return request;
    }

    private Category createCategory(Long id) {

        Category category = new Category();

        category.setId(id);
        category.setName("Shopping");
        category.setDescription("Shopping expenses");
        category.setType("EXPENSE");
        category.setUser(user);

        return category;
    }

    @Test
    void testAddCategory() {

        CategoryRequest request = createRequest();

        when(categoryRepository.existsByNameAndUser("Shopping", user))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> {
                    Category category = invocation.getArgument(0);
                    category.setId(1L);
                    return category;
                });

        CategoryResponse response =
                categoryService.addCategory(request, authentication);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Shopping", response.getName());
        assertEquals("EXPENSE", response.getType());

        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testAddCategoryWithDuplicateName() {

        CategoryRequest request = createRequest();

        when(categoryRepository.existsByNameAndUser("Shopping", user))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.addCategory(request, authentication)
        );

        assertEquals("Category already exists", exception.getMessage());

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void testGetAllCategories() {

        Category category = createCategory(1L);

        when(categoryRepository.findByUser(user))
                .thenReturn(List.of(category));

        List<CategoryResponse> responses =
                categoryService.getAllCategories(authentication);

        assertEquals(1, responses.size());
        assertEquals("Shopping", responses.get(0).getName());
        assertEquals("EXPENSE", responses.get(0).getType());

        verify(categoryRepository).findByUser(user);
    }

    @Test
    void testUpdateCategory() {

        Category category = createCategory(1L);

        CategoryRequest request = createRequest();
        request.setName("Food");
        request.setDescription("Food expenses");
        request.setType("EXPENSE");

        when(categoryRepository.findByIdAndUser(1L, user))
                .thenReturn(Optional.of(category));

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response =
                categoryService.updateCategory(1L, request, authentication);

        assertEquals("Food", response.getName());
        assertEquals("Food expenses", response.getDescription());
        assertEquals("EXPENSE", response.getType());

        verify(categoryRepository).save(category);
    }

    @Test
    void testUpdateCategoryWithDuplicateName() {

        Category category = createCategory(1L);

        CategoryRequest request = createRequest();
        request.setName("Food");

        when(categoryRepository.findByIdAndUser(1L, user))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByNameAndUser("Food", user))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.updateCategory(
                        1L, request, authentication)
        );

        assertEquals("Category already exists", exception.getMessage());

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void testUpdateCategoryNotFound() {

        CategoryRequest request = createRequest();

        when(categoryRepository.findByIdAndUser(99L, user))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.updateCategory(
                        99L, request, authentication)
        );

        assertEquals("Category not found", exception.getMessage());
    }

    @Test
    void testDeleteCategory() {

        Category category = createCategory(1L);

        when(categoryRepository.findByIdAndUser(1L, user))
                .thenReturn(Optional.of(category));

        assertDoesNotThrow(() ->
                categoryService.deleteCategory(1L, authentication));

        verify(categoryRepository).delete(category);
    }

    @Test
    void testDeleteCategoryNotFound() {

        when(categoryRepository.findByIdAndUser(99L, user))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.deleteCategory(99L, authentication)
        );

        assertEquals("Category not found", exception.getMessage());

        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    void testUserNotFound() {

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.getAllCategories(authentication)
        );

        assertEquals("User not found", exception.getMessage());
    }
}
