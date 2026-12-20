
package com.expensetracker.controller;

import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.service.ExpenseService;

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
class ExpenseControllerTest {

    @Mock
    private ExpenseService expenseService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ExpenseController expenseController;

    @Test
    void testAddExpenseSuccess() {

        ExpenseRequest request = mock(ExpenseRequest.class);
        ExpenseResponse expenseResponse = mock(ExpenseResponse.class);

        when(expenseService.addExpense(request, authentication))
                .thenReturn(expenseResponse);

        ResponseEntity<ExpenseResponse> response =
                expenseController.addExpense(request, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(expenseResponse, response.getBody());
    }

    @Test
    void testAddExpenseCallsService() {

        ExpenseRequest request = mock(ExpenseRequest.class);
        ExpenseResponse expenseResponse = mock(ExpenseResponse.class);

        when(expenseService.addExpense(request, authentication))
                .thenReturn(expenseResponse);

        expenseController.addExpense(request, authentication);

        verify(expenseService, times(1))
                .addExpense(request, authentication);
    }

    @Test
    void testGetAllExpensesSuccess() {

        ExpenseResponse expenseResponse = mock(ExpenseResponse.class);

        when(expenseService.getAllExpenses(authentication))
                .thenReturn(List.of(expenseResponse));

        ResponseEntity<List<ExpenseResponse>> response =
                expenseController.getAllExpenses(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertSame(expenseResponse, response.getBody().get(0));
    }

    @Test
    void testGetExpenseByIdSuccess() {

        Long expenseId = 1L;
        ExpenseResponse expenseResponse = mock(ExpenseResponse.class);

        when(expenseService.getExpenseById(expenseId, authentication))
                .thenReturn(expenseResponse);

        ResponseEntity<ExpenseResponse> response =
                expenseController.getExpenseById(expenseId, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expenseResponse, response.getBody());
    }

    @Test
    void testUpdateExpenseSuccess() {

        Long expenseId = 1L;
        ExpenseRequest request = mock(ExpenseRequest.class);
        ExpenseResponse expenseResponse = mock(ExpenseResponse.class);

        when(expenseService.updateExpense(
                expenseId, request, authentication))
                .thenReturn(expenseResponse);

        ResponseEntity<ExpenseResponse> response =
                expenseController.updateExpense(
                        expenseId, request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expenseResponse, response.getBody());
    }

    @Test
    void testDeleteExpenseSuccess() {

        Long expenseId = 1L;

        ResponseEntity<Void> response =
                expenseController.deleteExpense(expenseId, authentication);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(expenseService, times(1))
                .deleteExpense(expenseId, authentication);
    }

    @Test
    void testGetAllExpensesReturnsEmptyList() {

        when(expenseService.getAllExpenses(authentication))
                .thenReturn(List.of());

        ResponseEntity<List<ExpenseResponse>> response =
                expenseController.getAllExpenses(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }
}
