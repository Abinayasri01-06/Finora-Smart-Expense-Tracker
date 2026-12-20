package com.expensetracker.repository;

import com.expensetracker.model.Expense;
import com.expensetracker.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUser(User user);

    Optional<Expense> findByIdAndUser(Long id, User user);

    // Budget module - monthly expense
    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM Expense e
        WHERE e.user = :user
        AND e.expenseDate BETWEEN :startDate AND :endDate
    """)
    BigDecimal getTotalExpenseByUserAndDate(
            @Param("user") User user,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    // Dashboard - total expense
    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM Expense e
        WHERE e.user.id = :userId
    """)
    BigDecimal getTotalExpenseByUserId(
            @Param("userId") Long userId
    );

    // Dashboard - monthly expense
    @Query("""
        SELECT COALESCE(SUM(e.amount), 0)
        FROM Expense e
        WHERE e.user.id = :userId
        AND e.expenseDate BETWEEN :startDate AND :endDate
    """)
    BigDecimal getMonthlyExpense(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    List<Expense> findTop5ByUserIdOrderByExpenseDateDescIdDesc(Long userId);

    // Dashboard - top spending category
    @Query("""
    SELECT e.category.name
    FROM Expense e
    WHERE e.user.id = :userId
    GROUP BY e.category.name
    ORDER BY SUM(e.amount) DESC
""")
    List<String> findTopSpendingCategory(
            @Param("userId") Long userId
    );

    // Reports - category-wise expense
    @Query("""
    SELECT e.category.name, SUM(e.amount)
    FROM Expense e
    WHERE e.user.id = :userId
    AND e.expenseDate BETWEEN :startDate AND :endDate
    GROUP BY e.category.name
    ORDER BY SUM(e.amount) DESC
""")
    List<Object[]> getCategoryWiseExpense(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}