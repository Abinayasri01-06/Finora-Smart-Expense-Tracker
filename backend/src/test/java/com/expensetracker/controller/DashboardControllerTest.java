
package com.expensetracker.controller;

import com.expensetracker.dto.DashboardResponse;
import com.expensetracker.service.DashboardService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private DashboardService dashboardService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private DashboardController dashboardController;

    @Test
    void testGetDashboardSuccess() {

        DashboardResponse dashboardResponse =
                mock(DashboardResponse.class);

        when(dashboardService.getDashboard(authentication))
                .thenReturn(dashboardResponse);

        ResponseEntity<DashboardResponse> response =
                dashboardController.getDashboard(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(dashboardResponse, response.getBody());
    }

    @Test
    void testGetDashboardCallsService() {

        DashboardResponse dashboardResponse =
                mock(DashboardResponse.class);

        when(dashboardService.getDashboard(authentication))
                .thenReturn(dashboardResponse);

        dashboardController.getDashboard(authentication);

        verify(dashboardService, times(1))
                .getDashboard(authentication);
    }

    @Test
    void testGetDashboardReturnsNullResponse() {

        when(dashboardService.getDashboard(authentication))
                .thenReturn(null);

        ResponseEntity<DashboardResponse> response =
                dashboardController.getDashboard(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
    }
}
