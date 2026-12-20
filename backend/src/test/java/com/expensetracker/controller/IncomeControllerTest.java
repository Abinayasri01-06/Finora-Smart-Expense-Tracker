
package com.expensetracker.controller;

import com.expensetracker.dto.IncomeRequest;
import com.expensetracker.dto.IncomeResponse;
import com.expensetracker.service.IncomeService;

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
class IncomeControllerTest {

    @Mock
    private IncomeService incomeService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private IncomeController incomeController;

    @Test
    void testAddIncomeSuccess() {

        IncomeRequest request = mock(IncomeRequest.class);
        IncomeResponse incomeResponse = mock(IncomeResponse.class);

        when(incomeService.addIncome(request, authentication))
                .thenReturn(incomeResponse);

        ResponseEntity<IncomeResponse> response =
                incomeController.addIncome(request, authentication);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(incomeResponse, response.getBody());
    }

    @Test
    void testAddIncomeCallsService() {

        IncomeRequest request = mock(IncomeRequest.class);
        IncomeResponse incomeResponse = mock(IncomeResponse.class);

        when(incomeService.addIncome(request, authentication))
                .thenReturn(incomeResponse);

        incomeController.addIncome(request, authentication);

        verify(incomeService, times(1))
                .addIncome(request, authentication);
    }

    @Test
    void testGetAllIncomesSuccess() {

        IncomeResponse incomeResponse = mock(IncomeResponse.class);

        when(incomeService.getAllIncomes(authentication))
                .thenReturn(List.of(incomeResponse));

        ResponseEntity<List<IncomeResponse>> response =
                incomeController.getAllIncomes(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertSame(incomeResponse, response.getBody().get(0));
    }

    @Test
    void testGetIncomeByIdSuccess() {

        Long incomeId = 1L;
        IncomeResponse incomeResponse = mock(IncomeResponse.class);

        when(incomeService.getIncomeById(incomeId, authentication))
                .thenReturn(incomeResponse);

        ResponseEntity<IncomeResponse> response =
                incomeController.getIncomeById(incomeId, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(incomeResponse, response.getBody());
    }

    @Test
    void testUpdateIncomeSuccess() {

        Long incomeId = 1L;
        IncomeRequest request = mock(IncomeRequest.class);
        IncomeResponse incomeResponse = mock(IncomeResponse.class);

        when(incomeService.updateIncome(
                incomeId, request, authentication))
                .thenReturn(incomeResponse);

        ResponseEntity<IncomeResponse> response =
                incomeController.updateIncome(
                        incomeId, request, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(incomeResponse, response.getBody());
    }

    @Test
    void testDeleteIncomeSuccess() {

        Long incomeId = 1L;

        ResponseEntity<Void> response =
                incomeController.deleteIncome(incomeId, authentication);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(incomeService, times(1))
                .deleteIncome(incomeId, authentication);
    }

    @Test
    void testGetAllIncomesReturnsEmptyList() {

        when(incomeService.getAllIncomes(authentication))
                .thenReturn(List.of());

        ResponseEntity<List<IncomeResponse>> response =
                incomeController.getAllIncomes(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }
}

