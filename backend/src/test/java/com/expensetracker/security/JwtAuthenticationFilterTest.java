
package com.expensetracker.security;

import jakarta.servlet.FilterChain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();

        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // Test 1: Missing Authorization header
    @Test
    void testMissingAuthorizationHeader() throws Exception {

        request.setServletPath("/api/expenses");

        jwtAuthenticationFilter.doFilter(
                request, response, filterChain
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    // Test 2: Invalid Authorization header
    @Test
    void testInvalidAuthorizationHeader() throws Exception {

        request.setServletPath("/api/expenses");
        request.addHeader("Authorization", "Basic invalid-token");

        jwtAuthenticationFilter.doFilter(
                request, response, filterChain
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    // Test 3: Valid JWT authentication
    @Test
    void testValidJwtAuthentication() throws Exception {

        String email = "test@gmail.com";
        String token = "valid-jwt-token";

        UserDetails userDetails = User.withUsername(email)
                .password("encodedPassword")
                .authorities("ROLE_USER")
                .build();

        request.setServletPath("/api/expenses");
        request.addHeader("Authorization", "Bearer " + token);

        when(jwtService.extractEmail(token)).thenReturn(email);

        when(userDetailsService.loadUserByUsername(email))
                .thenReturn(userDetails);

        when(jwtService.isTokenValid(token, email))
                .thenReturn(true);

        jwtAuthenticationFilter.doFilter(
                request, response, filterChain
        );

        assertNotNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        assertEquals(
                email,
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName()
        );

        verify(userDetailsService).loadUserByUsername(email);
        verify(filterChain).doFilter(request, response);
    }

    // Test 4: Invalid JWT token
    @Test
    void testInvalidJwtToken() throws Exception {

        request.setServletPath("/api/expenses");
        request.addHeader("Authorization", "Bearer invalid-token");

        when(jwtService.extractEmail("invalid-token"))
                .thenThrow(new RuntimeException("Invalid token"));

        jwtAuthenticationFilter.doFilter(
                request, response, filterChain
        );

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(filterChain).doFilter(request, response);
    }

    // Test 5: Public URL should skip JWT filter
    @Test
    void testPublicUrlShouldNotFilter() {

        List<String> publicUrls = List.of(
                "/",
                "/index.html",
                "/login.html",
                "/register.html",
                "/api/auth/login",
                "/api/auth/register",
                "/api/test"
        );

        for (String url : publicUrls) {

            request.setServletPath(url);

            assertTrue(
                    jwtAuthenticationFilter.shouldNotFilter(request),
                    "JWT filter should skip: " + url
            );
        }
    }
}

