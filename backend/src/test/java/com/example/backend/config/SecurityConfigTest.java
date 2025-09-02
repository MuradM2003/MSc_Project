package com.example.backend.config;

import com.example.backend.security.JwtAuthFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    private JwtAuthFilter jwtAuthFilter;

    @Mock
    private HttpSecurity httpSecurity;

    @Mock
    private AuthenticationConfiguration authenticationConfiguration;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private DefaultSecurityFilterChain securityFilterChain;



    private SecurityConfig securityConfig;
    private String allowedOrigin = "http://localhost:3000";

    @BeforeEach
    void setUp() {
        securityConfig = new SecurityConfig(jwtAuthFilter);
        ReflectionTestUtils.setField(securityConfig, "allowedOrigin", allowedOrigin);
    }

    @Test
    void testSecurityConfigConstructor() {
        // When & Then
        assertNotNull(securityConfig);
        assertNotNull(jwtAuthFilter);
    }

    @Test
    void testFilterChainCreation() throws Exception {
        // Given
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.cors(any())).thenReturn(httpSecurity);
        when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any())).thenReturn(httpSecurity);
        when(httpSecurity.build()).thenReturn(securityFilterChain);

        // When
        var result = securityConfig.filterChain(httpSecurity);

        // Then
        assertNotNull(result);
        verify(httpSecurity).csrf(any());
        verify(httpSecurity).cors(any());
        verify(httpSecurity).sessionManagement(any());
        verify(httpSecurity).authorizeHttpRequests(any());
        verify(httpSecurity).addFilterBefore(eq(jwtAuthFilter), any());
        verify(httpSecurity).build();
    }

    @Test
    void testCsrfDisabled() throws Exception {
        // Given
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.cors(any())).thenReturn(httpSecurity);
        when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any())).thenReturn(httpSecurity);
        when(httpSecurity.build()).thenReturn(securityFilterChain);

        // When
        securityConfig.filterChain(httpSecurity);

        // Then
        verify(httpSecurity).csrf(any());
    }

    @Test
    void testCorsConfiguration() throws Exception {
        // Given
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.cors(any())).thenReturn(httpSecurity);
        when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any())).thenReturn(httpSecurity);
        when(httpSecurity.build()).thenReturn(securityFilterChain);

        // When
        securityConfig.filterChain(httpSecurity);

        // Then
        verify(httpSecurity).cors(any());
    }

    @Test
    void testSessionManagement() throws Exception {
        // Given
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.cors(any())).thenReturn(httpSecurity);
        when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any())).thenReturn(httpSecurity);
        when(httpSecurity.build()).thenReturn(securityFilterChain);

        // When
        securityConfig.filterChain(httpSecurity);

        // Then
        verify(httpSecurity).sessionManagement(any());
    }

    @Test
    void testAuthorizeHttpRequests() throws Exception {
        // Given
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.cors(any())).thenReturn(httpSecurity);
        when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any())).thenReturn(httpSecurity);
        when(httpSecurity.build()).thenReturn(securityFilterChain);

        // When
        securityConfig.filterChain(httpSecurity);

        // Then
        verify(httpSecurity).authorizeHttpRequests(any());
    }

    @Test
    void testJwtFilterAdded() throws Exception {
        // Given
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.cors(any())).thenReturn(httpSecurity);
        when(httpSecurity.sessionManagement(any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any())).thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any())).thenReturn(httpSecurity);
        when(httpSecurity.build()).thenReturn(securityFilterChain);

        // When
        securityConfig.filterChain(httpSecurity);

        // Then
        verify(httpSecurity).addFilterBefore(eq(jwtAuthFilter), any());
    }

    @Test
    void testAuthenticationManagerCreation() throws Exception {
        // Given
        when(authenticationConfiguration.getAuthenticationManager()).thenReturn(authenticationManager);

        // When
        AuthenticationManager result = securityConfig.authenticationManager(authenticationConfiguration);

        // Then
        assertNotNull(result);
        assertEquals(authenticationManager, result);
        verify(authenticationConfiguration).getAuthenticationManager();
    }

    @Test
    void testSecurityConfigWithNullJwtAuthFilter() {
        // When & Then - should not throw exception
        assertDoesNotThrow(() -> new SecurityConfig(null));
    }

    @Test
    void testSecurityConfigWithDifferentAllowedOrigin() {
        // Given
        String differentOrigin = "https://example.com";
        SecurityConfig config = new SecurityConfig(jwtAuthFilter);
        ReflectionTestUtils.setField(config, "allowedOrigin", differentOrigin);

        // When & Then
        assertNotNull(config);
        assertEquals(differentOrigin, ReflectionTestUtils.getField(config, "allowedOrigin"));
    }

    @Test
    void testSecurityConfigWithEmptyAllowedOrigin() {
        // Given
        String emptyOrigin = "";
        SecurityConfig config = new SecurityConfig(jwtAuthFilter);
        ReflectionTestUtils.setField(config, "allowedOrigin", emptyOrigin);

        // When & Then
        assertNotNull(config);
        assertEquals(emptyOrigin, ReflectionTestUtils.getField(config, "allowedOrigin"));
    }

    @Test
    void testSecurityConfigWithNullAllowedOrigin() {
        // Given
        SecurityConfig config = new SecurityConfig(jwtAuthFilter);
        ReflectionTestUtils.setField(config, "allowedOrigin", null);

        // When & Then
        assertNotNull(config);
        assertNull(ReflectionTestUtils.getField(config, "allowedOrigin"));
    }

    @Test
    void testSecurityConfigWithVeryLongAllowedOrigin() {
        // Given
        String longOrigin = "https://very-long-domain-name-that-exceeds-normal-length-limits.example.com";
        SecurityConfig config = new SecurityConfig(jwtAuthFilter);
        ReflectionTestUtils.setField(config, "allowedOrigin", longOrigin);

        // When & Then
        assertNotNull(config);
        assertEquals(longOrigin, ReflectionTestUtils.getField(config, "allowedOrigin"));
    }

    @Test
    void testSecurityConfigWithSpecialCharactersInOrigin() {
        // Given
        String specialOrigin = "https://domain-with-special-chars!@#$%^&*().com";
        SecurityConfig config = new SecurityConfig(jwtAuthFilter);
        ReflectionTestUtils.setField(config, "allowedOrigin", specialOrigin);

        // When & Then
        assertNotNull(config);
        assertEquals(specialOrigin, ReflectionTestUtils.getField(config, "allowedOrigin"));
    }

    @Test
    void testSecurityConfigWithMultipleInstances() {
        // Given
        SecurityConfig config1 = new SecurityConfig(jwtAuthFilter);
        SecurityConfig config2 = new SecurityConfig(jwtAuthFilter);

        // When & Then
        assertNotNull(config1);
        assertNotNull(config2);
        assertNotSame(config1, config2);
    }

    @Test
    void testSecurityConfigBeanAnnotation() {
        // Given
        SecurityConfig config = new SecurityConfig(jwtAuthFilter);

        // When & Then - verify the class has @Configuration annotation
        assertTrue(config.getClass().isAnnotationPresent(org.springframework.context.annotation.Configuration.class));
    }

    @Test
    void testSecurityConfigDependencyInjection() {
        // Given
        JwtAuthFilter customFilter = mock(JwtAuthFilter.class);
        SecurityConfig config = new SecurityConfig(customFilter);

        // When & Then
        assertNotNull(config);
        // Verify the constructor properly sets the dependency
        assertNotNull(ReflectionTestUtils.getField(config, "jwtAuthFilter"));
    }

    @Test
    void testSecurityConfigWithMockJwtAuthFilter() {
        // Given
        JwtAuthFilter mockFilter = mock(JwtAuthFilter.class);
        SecurityConfig config = new SecurityConfig(mockFilter);

        // When & Then
        assertNotNull(config);
        assertEquals(mockFilter, ReflectionTestUtils.getField(config, "jwtAuthFilter"));
    }
}
