
package com.expensetracker.service;

import com.expensetracker.dto.CategoryRequest;
import com.expensetracker.dto.CategoryResponse;
import com.expensetracker.model.Category;
import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    private CategoryResponse convertToResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getType(),
                category.getCreatedAt()
        );
    }

    @Transactional
    public CategoryResponse addCategory(
            CategoryRequest request,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        if (categoryRepository.existsByNameAndUser(
                request.getName().trim(), user)) {
            throw new IllegalArgumentException(
                    "Category already exists");
        }

        Category category = new Category();
        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setType(request.getType().toUpperCase());
        category.setUser(user);

        return convertToResponse(
                categoryRepository.save(category)
        );
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories(
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        return categoryRepository.findByUser(user)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse updateCategory(
            Long id,
            CategoryRequest request,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        Category category = categoryRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        String newName = request.getName().trim();

        if (!category.getName().equalsIgnoreCase(newName)
                && categoryRepository.existsByNameAndUser(newName, user)) {
            throw new IllegalArgumentException(
                    "Category already exists");
        }

        category.setName(newName);
        category.setDescription(request.getDescription());
        category.setType(request.getType().toUpperCase());

        return convertToResponse(
                categoryRepository.save(category)
        );
    }

    @Transactional
    public void deleteCategory(
            Long id,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        Category category = categoryRepository
                .findByIdAndUser(id, user)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        categoryRepository.delete(category);
    }
}
