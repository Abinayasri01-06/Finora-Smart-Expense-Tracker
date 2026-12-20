
package com.expensetracker.controller;

import com.expensetracker.dto.RegisterRequest;
import com.expensetracker.dto.LoginRequest;
import com.expensetracker.dto.LoginResponse;
import com.expensetracker.service.UserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void testRegisterUserSuccess() {

        RegisterRequest request = mock(RegisterRequest.class);

        ResponseEntity<String> response =
                userController.register(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("User registered successfully!", response.getBody());
    }

    @Test
    void testRegisterUserCallsService() {

        RegisterRequest request = mock(RegisterRequest.class);

        userController.register(request);

        verify(userService, times(1)).registerUser(request);
    }

    @Test
    void testLoginUserSuccess() {

        LoginRequest request = mock(LoginRequest.class);
        LoginResponse loginResponse = mock(LoginResponse.class);

        when(userService.loginUser(request)).thenReturn(loginResponse);

        ResponseEntity<LoginResponse> response =
                userController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(loginResponse, response.getBody());
    }

    @Test
    void testLoginUserCallsService() {

        LoginRequest request = mock(LoginRequest.class);
        LoginResponse loginResponse = mock(LoginResponse.class);

        when(userService.loginUser(request)).thenReturn(loginResponse);

        userController.login(request);

        verify(userService, times(1)).loginUser(request);
    }

    @Test
    void testGetCurrentUserSuccess() {

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        "test@gmail.com",
                        null
                );

        ResponseEntity<String> response =
                userController.getCurrentUser(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
                "Authenticated user: test@gmail.com",
                response.getBody()
        );
    }
}
