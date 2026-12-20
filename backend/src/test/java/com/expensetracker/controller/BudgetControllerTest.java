
package com.expensetracker.controller;

import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.service.BudgetService;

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
class BudgetControllerTest {

    @Mock
    private BudgetService budgetService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private BudgetController budgetController;

    @Test
    void testAddBudgetSuccess() {

        BudgetRequest request = mock(BudgetRequest.class);
        BudgetResponse budgetResponse = mock(BudgetResponse.class);

        when(budgetService.addBudget(request, authentication))
                .thenReturn(budgetResponse);

        ResponseEntity<BudgetResponse> response =
                budgetController.addBudget(request, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(budgetResponse, response.getBody());
    }

    @Test
    void testAddBudgetCallsService() {

        BudgetRequest request = mock(BudgetRequest.class);
        BudgetResponse budgetResponse = mock(BudgetResponse.class);

        when(budgetService.addBudget(request, authentication))
                .thenReturn(budgetResponse);

        budgetController.addBudget(request, authentication);

        verify(budgetService, times(1))
                .addBudget(request, authentication);
    }

    @Test
    void testGetAllBudgetsSuccess() {

        BudgetResponse budgetResponse = mock(BudgetResponse.class);

        when(budgetService.getAllBudgets(authentication))
                .thenReturn(List.of(budgetResponse));

        ResponseEntity<List<BudgetResponse>> response =
                budgetController.getAllBudgets(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertSame(budgetResponse, response.getBody().get(0));
    }

    @Test
    void testGetBudgetByIdSuccess() {

        Long budgetId = 1L;
        BudgetResponse budgetResponse = mock(BudgetResponse.class);

        when(budgetService.getBudgetById(budgetId, authentication))
                .thenReturn(budgetResponse);

        ResponseEntity<BudgetResponse> response =
                budgetController.getBudgetById(budgetId, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(budgetResponse, response.getBody());
    }

    @Test
    void testUpdateBudgetSuccess() {

        Long budgetId = 1L;
        BudgetRequest request = mock(BudgetRequest.class);
        BudgetResponse budgetResponse = mock(BudgetResponse.class);

        when(budgetService.updateBudget(
                budgetId, request, authentication))
                .thenReturn(budgetResponse);

        ResponseEntity<BudgetResponse> response =
                budgetController.updateBudget(
                        budgetId, request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(budgetResponse, response.getBody());
    }

    @Test
    void testDeleteBudgetSuccess() {

        Long budgetId = 1L;

        ResponseEntity<Void> response =
                budgetController.deleteBudget(budgetId, authentication);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(budgetService, times(1))
                .deleteBudget(budgetId, authentication);
    }

    @Test
    void testGetAllBudgetsReturnsEmptyList() {

        when(budgetService.getAllBudgets(authentication))
                .thenReturn(List.of());

        ResponseEntity<List<BudgetResponse>> response =
                budgetController.getAllBudgets(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }
}
