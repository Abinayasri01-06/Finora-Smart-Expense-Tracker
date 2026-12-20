
package com.expensetracker.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
})
class ExpenseValidationTest {

    @Autowired
    private Validator validator;

    private ExpenseRequest request;

    @BeforeEach
    void setUp() {

        request = new ExpenseRequest();
        request.setAmount(new BigDecimal("100.00"));
        request.setCategoryId(1L);
        request.setDescription("Food expense");
    }

    @Test
    void validExpenseRequestShouldPass() {

        Set<ConstraintViolation<ExpenseRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void nullAmountShouldFail() {

        request.setAmount(null);

        Set<ConstraintViolation<ExpenseRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void zeroAmountShouldFail() {

        request.setAmount(BigDecimal.ZERO);

        Set<ConstraintViolation<ExpenseRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void negativeAmountShouldFail() {

        request.setAmount(new BigDecimal("-100"));

        Set<ConstraintViolation<ExpenseRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void nullCategoryIdShouldFail() {

        request.setCategoryId(null);

        Set<ConstraintViolation<ExpenseRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void descriptionAbove500CharactersShouldFail() {

        request.setDescription("A".repeat(501));

        Set<ConstraintViolation<ExpenseRequest>> violations =
                validator.validate(request);

        assertFalse(violations.isEmpty());
    }

    @Test
    void descriptionOf500CharactersShouldPass() {

        request.setDescription("A".repeat(500));

        Set<ConstraintViolation<ExpenseRequest>> violations =
                validator.validate(request);

        assertTrue(violations.isEmpty());
    }
}
