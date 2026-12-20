
package com.expensetracker.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

@SpringBootTest(
        properties = "jwt.secret=ThisIsASecretKeyForJwtTesting12345678901234567890"
)
@Import(SecurityConfigTest.TestConfig.class)
class SecurityConfigTest {

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @TestConfiguration
    static class TestConfig {

        @Bean
        JwtAuthenticationFilter jwtAuthenticationFilter() {
            return mock(JwtAuthenticationFilter.class);
        }
    }

    @Test
    void testSecurityConfigCreation() {
        assertNotNull(securityConfig);
    }

    @Test
    void testAuthenticationManagerBean() {
        assertNotNull(authenticationManager);
    }

    @Test
    void testSecurityFilterChainBean() {
        assertNotNull(securityFilterChain);
    }
}
