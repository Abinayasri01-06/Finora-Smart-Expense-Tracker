package com.expensetracker.service;

import com.expensetracker.dto.IncomeRequest;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.model.Category;
import com.expensetracker.model.Income;
import com.expensetracker.model.User;
import com.expensetracker.repository.CategoryRepository;
import com.expensetracker.repository.IncomeRepository;
import com.expensetracker.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class IncomeServiceTest {

    @Mock
    private IncomeRepository incomeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private Authentication authentication;

    @Mock
    private User user;

    @Mock
    private User categoryUser;

    @Mock
    private Category category;

    @InjectMocks
    private IncomeService incomeService;

    private IncomeRequest request;
    @BeforeEach
    void setUp() {

        lenient().when(authentication.getName())
                .thenReturn("test@gmail.com");

        lenient().when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        lenient().when(user.getId()).thenReturn(1L);

        lenient().when(categoryRepository.findById(10L))
                .thenReturn(Optional.of(category));

        lenient().when(category.getUser()).thenReturn(categoryUser);

        lenient().when(categoryUser.getId()).thenReturn(1L);

        lenient().when(category.getType()).thenReturn("INCOME");

        lenient().when(category.getName()).thenReturn("Salary");

        request = new IncomeRequest();

        request.setAmount(new BigDecimal("25000.00"));
        request.setSource("Monthly Salary");
        request.setCategoryId(10L);
        request.setDescription("December salary");
        request.setIncomeDate(LocalDate.of(2026, 12, 1));
    }

    @Test
    void testAddIncome() {

        when(incomeRepository.save(any(Income.class)))
                .thenAnswer(invocation -> {
                    Income income = invocation.getArgument(0);
                    income.setId(1L);
                    return income;
                });

        IncomeResponse response =
                incomeService.addIncome(request, authentication);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("25000.00"), response.getAmount());
        assertEquals("Monthly Salary", response.getSource());
        assertEquals("Salary", response.getCategoryName());

        verify(incomeRepository, times(1)).save(any(Income.class));
    }

    @Test
    void testGetAllIncomes() {

        Income income = createIncome(1L);

        when(incomeRepository.findByUserId(1L))
                .thenReturn(List.of(income));

        List<IncomeResponse> response =
                incomeService.getAllIncomes(authentication);

        assertEquals(1, response.size());
        assertEquals("Monthly Salary", response.get(0).getSource());

        verify(incomeRepository).findByUserId(1L);
    }

    @Test
    void testGetIncomeById() {

        Income income = createIncome(1L);

        when(incomeRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(income));

        IncomeResponse response =
                incomeService.getIncomeById(1L, authentication);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Salary", response.getCategoryName());
    }

    @Test
    void testUpdateIncome() {

        Income income = createIncome(1L);

        when(incomeRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(income));

        when(incomeRepository.save(any(Income.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        request.setAmount(new BigDecimal("30000.00"));
        request.setSource("Updated Salary");

        IncomeResponse response =
                incomeService.updateIncome(1L, request, authentication);

        assertEquals(new BigDecimal("30000.00"), response.getAmount());
        assertEquals("Updated Salary", response.getSource());

        verify(incomeRepository).save(income);
    }

    @Test
    void testDeleteIncome() {

        Income income = createIncome(1L);

        when(incomeRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(income));

        incomeService.deleteIncome(1L, authentication);

        verify(incomeRepository, times(1)).delete(income);
    }

    @Test
    void testIncomeNotFound() {

        when(incomeRepository.findByIdAndUserId(99L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> incomeService.getIncomeById(99L, authentication)
        );

        verify(incomeRepository, never()).save(any(Income.class));
    }

    @Test
    void testCategoryNotFound() {

        when(categoryRepository.findById(10L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> incomeService.addIncome(request, authentication)
        );

        verify(incomeRepository, never()).save(any(Income.class));
    }

    @Test
    void testCannotUseAnotherUsersCategory() {

        when(categoryUser.getId()).thenReturn(2L);

        assertThrows(
                IllegalArgumentException.class,
                () -> incomeService.addIncome(request, authentication)
        );

        verify(incomeRepository, never()).save(any(Income.class));
    }

    @Test
    void testExpenseCategoryCannotBeUsedForIncome() {

        when(categoryUser.getId()).thenReturn(1L);
        when(category.getType()).thenReturn("EXPENSE");

        assertThrows(
                IllegalArgumentException.class,
                () -> incomeService.addIncome(request, authentication)
        );

        verify(incomeRepository, never()).save(any(Income.class));
    }

    private Income createIncome(Long id) {

        Income income = new Income();

        income.setId(id);
        income.setAmount(new BigDecimal("25000.00"));
        income.setSource("Monthly Salary");
        income.setDescription("December salary");
        income.setIncomeDate(LocalDate.of(2026, 12, 1));
        income.setCategory(category);
        income.setUser(user);

        return income;
    }
}
