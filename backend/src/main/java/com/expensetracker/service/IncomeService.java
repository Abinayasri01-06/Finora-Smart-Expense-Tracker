
package com.expensetracker.service;

import com.expensetracker.dto.IncomeRequest;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.model.Category;
import com.expensetracker.model.Income;
import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.IncomeRepository;
import com.expensetracker.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public IncomeService(
            IncomeRepository incomeRepository,
            UserRepository userRepository,
            CategoryRepository categoryRepository) {

        this.incomeRepository = incomeRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    private User getCurrentUser(Authentication authentication) {

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));
    }

    // Validate category belongs to current user and is INCOME type
    private Category getIncomeCategory(Long categoryId, User user) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Category not found"));

        if (!category.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "You cannot use another user's category");
        }

        if (!"INCOME".equalsIgnoreCase(category.getType())) {
            throw new IllegalArgumentException(
                    "Only INCOME categories can be used for income");
        }

        return category;
    }

    private IncomeResponse convertToResponse(Income income) {

        return new IncomeResponse(
                income.getId(),
                income.getAmount(),
                income.getSource(),
                income.getCategory().getName(),
                income.getDescription(),
                income.getIncomeDate(),
                income.getCreatedAt()
        );
    }

    @Transactional
    public IncomeResponse addIncome(
            IncomeRequest request,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        Category category = getIncomeCategory(
                request.getCategoryId(), user);

        Income income = new Income();

        income.setAmount(request.getAmount());
        income.setSource(request.getSource());
        income.setCategory(category);
        income.setDescription(request.getDescription());

        income.setIncomeDate(
                request.getIncomeDate() != null
                        ? request.getIncomeDate()
                        : LocalDate.now()
        );

        income.setUser(user);

        Income savedIncome = incomeRepository.save(income);

        return convertToResponse(savedIncome);
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getAllIncomes(
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        return incomeRepository.findByUserId(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncomeResponse getIncomeById(
            Long id,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        Income income = incomeRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Income not found"));

        return convertToResponse(income);
    }

    @Transactional
    public IncomeResponse updateIncome(
            Long id,
            IncomeRequest request,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        Income income = incomeRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Income not found"));

        Category category = getIncomeCategory(
                request.getCategoryId(), user);

        income.setAmount(request.getAmount());
        income.setSource(request.getSource());
        income.setCategory(category);
        income.setDescription(request.getDescription());

        if (request.getIncomeDate() != null) {
            income.setIncomeDate(request.getIncomeDate());
        }

        Income updatedIncome = incomeRepository.save(income);

        return convertToResponse(updatedIncome);
    }

    @Transactional
    public void deleteIncome(
            Long id,
            Authentication authentication) {

        User user = getCurrentUser(authentication);

        Income income = incomeRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Income not found"));

        incomeRepository.delete(income);
    }
}
