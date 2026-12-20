
package com.expensetracker.controller;

import com.expensetracker.dto.CategoryRequest;
import com.expensetracker.dto.CategoryResponse;
import com.expensetracker.service.CategoryService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private CategoryController categoryController;

    @Test
    void testAddCategorySuccess() {

        CategoryRequest request = mock(CategoryRequest.class);
        CategoryResponse categoryResponse = mock(CategoryResponse.class);

        when(categoryService.addCategory(request, authentication))
                .thenReturn(categoryResponse);

        ResponseEntity<CategoryResponse> response =
                categoryController.addCategory(request, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(categoryResponse, response.getBody());
    }

    @Test
    void testAddCategoryCallsService() {

        CategoryRequest request = mock(CategoryRequest.class);
        CategoryResponse categoryResponse = mock(CategoryResponse.class);

        when(categoryService.addCategory(request, authentication))
                .thenReturn(categoryResponse);

        categoryController.addCategory(request, authentication);

        verify(categoryService, times(1))
                .addCategory(request, authentication);
    }

    @Test
    void testGetAllCategoriesSuccess() {

        CategoryResponse categoryResponse = mock(CategoryResponse.class);

        when(categoryService.getAllCategories(authentication))
                .thenReturn(List.of(categoryResponse));

        ResponseEntity<List<CategoryResponse>> response =
                categoryController.getAllCategories(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertSame(categoryResponse, response.getBody().get(0));
    }

    @Test
    void testGetAllCategoriesReturnsEmptyList() {

        when(categoryService.getAllCategories(authentication))
                .thenReturn(List.of());

        ResponseEntity<List<CategoryResponse>> response =
                categoryController.getAllCategories(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void testUpdateCategorySuccess() {

        Long categoryId = 1L;
        CategoryRequest request = mock(CategoryRequest.class);
        CategoryResponse categoryResponse = mock(CategoryResponse.class);

        when(categoryService.updateCategory(
                categoryId, request, authentication))
                .thenReturn(categoryResponse);

        ResponseEntity<CategoryResponse> response =
                categoryController.updateCategory(
                        categoryId, request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(categoryResponse, response.getBody());
    }

    @Test
    void testDeleteCategorySuccess() {

        Long categoryId = 1L;

        ResponseEntity<Void> response =
                categoryController.deleteCategory(categoryId, authentication);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(categoryService, times(1))
                .deleteCategory(categoryId, authentication);
    }
}
