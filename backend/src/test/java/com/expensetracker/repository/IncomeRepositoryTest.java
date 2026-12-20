
package com.expensetracker.repository;

import com.expensetracker.model.Category;
import com.expensetracker.model.Income;
import com.expensetracker.model.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class IncomeRepositoryTest {

    @Autowired
    private IncomeRepository incomeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private User user;
    private Category category;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setName("Income Test User");
        user.setEmail("income-repo-test@gmail.com");
        user.setPassword("encodedPassword");

        user = userRepository.save(user);

        category = new Category();
        category.setName("Salary");
        category.setDescription("Monthly salary");
        category.setType("INCOME");
        category.setUser(user);

        category = categoryRepository.save(category);
    }

    private Income createIncome(String amount, LocalDate date) {

        Income income = new Income();

        income.setAmount(new BigDecimal(amount));
        income.setSource("Monthly Salary");
        income.setDescription("Test income");
        income.setIncomeDate(date);
        income.setCategory(category);
        income.setUser(user);

        return incomeRepository.save(income);
    }

    @Test
    void testSaveIncome() {

        Income income = createIncome(
                "30000.00",
                LocalDate.of(2026, 12, 10)
        );

        assertNotNull(income.getId());
        assertEquals(
                0,
                new BigDecimal("30000.00").compareTo(income.getAmount())
        );
    }

    @Test
    void testFindByUserId() {

        createIncome("30000.00", LocalDate.of(2026, 12, 10));

        List<Income> incomes =
                incomeRepository.findByUserId(user.getId());

        assertEquals(1, incomes.size());
    }

    @Test
    void testFindByIdAndUserId() {

        Income income = createIncome(
                "30000.00",
                LocalDate.of(2026, 12, 10)
        );

        Optional<Income> result =
                incomeRepository.findByIdAndUserId(
                        income.getId(),
                        user.getId()
                );

        assertTrue(result.isPresent());
    }

    @Test
    void testGetTotalIncomeByUserId() {

        createIncome("30000.00", LocalDate.of(2026, 12, 10));
        createIncome("5000.00", LocalDate.of(2026, 12, 15));

        BigDecimal total =
                incomeRepository.getTotalIncomeByUserId(user.getId());

        assertEquals(
                0,
                new BigDecimal("35000.00").compareTo(total)
        );
    }

    @Test
    void testGetMonthlyIncome() {

        createIncome("30000.00", LocalDate.of(2026, 12, 10));
        createIncome("5000.00", LocalDate.of(2026, 12, 15));

        BigDecimal total =
                incomeRepository.getMonthlyIncome(
                        user.getId(),
                        LocalDate.of(2026, 12, 1),
                        LocalDate.of(2026, 12, 31)
                );

        assertEquals(
                0,
                new BigDecimal("35000.00").compareTo(total)
        );
    }

    @Test
    void testFindTop5ByUserIdOrderByIncomeDateDescIdDesc() {

        createIncome("10000.00", LocalDate.of(2026, 12, 10));
        createIncome("20000.00", LocalDate.of(2026, 12, 11));
        createIncome("30000.00", LocalDate.of(2026, 12, 12));

        List<Income> incomes =
                incomeRepository
                        .findTop5ByUserIdOrderByIncomeDateDescIdDesc(
                                user.getId()
                        );

        assertEquals(3, incomes.size());

        assertEquals(
                LocalDate.of(2026, 12, 12),
                incomes.get(0).getIncomeDate()
        );
    }
}
