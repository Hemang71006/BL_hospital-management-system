package com.example.hms.config;

import com.example.hms.service.CustomUserDetailsService;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Project Name : Hospital Management System
 * Module       : JWT Security
 * Author       : Hemang
 * Date         : 09-11-2026
 *
 * Description:
 * Tests JWT authentication filter behavior.
 * Verifies Authorization header processing, token validation,
 * exception handling and SecurityContext authentication.
 */

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {

        // Clear previous authentication before every test
        SecurityContextHolder.clearContext();

        userDetails = User.withUsername("hemang@example.com")
                .password("encoded-password")
                .roles("USER")
                .build();
    }

    // Requests without an Authorization header must pass through untouched
    @Test
    void shouldContinueWhenAuthorizationHeaderIsMissing() throws Exception {

        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isNull();
    }

    // Non-Bearer authorization schemes must be ignored
    @Test
    void shouldContinueWhenAuthorizationHeaderIsNotBearer() throws Exception {

        when(request.getHeader("Authorization")).thenReturn("Basic some-token");

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    // A valid token must populate the security context
    @Test
    void shouldAuthenticateUserWithValidToken() throws Exception {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer valid-token");
        when(jwtService.extractUsername("valid-token"))
                .thenReturn("hemang@example.com");
        when(userDetailsService.loadUserByUsername("hemang@example.com"))
                .thenReturn(userDetails);
        when(jwtService.isTokenValid("valid-token", userDetails))
                .thenReturn(true);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken)
                        SecurityContextHolder.getContext().getAuthentication();

        assertThat(authentication).isNotNull();
        assertThat(authentication.getName()).isEqualTo("hemang@example.com");
        assertThat(authentication.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");

        verify(filterChain).doFilter(request, response);
    }

    // A token that fails validation must not authenticate the request
    @Test
    void shouldNotAuthenticateUserWithInvalidToken() throws Exception {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer invalid-token");
        when(jwtService.extractUsername("invalid-token"))
                .thenReturn("hemang@example.com");
        when(userDetailsService.loadUserByUsername("hemang@example.com"))
                .thenReturn(userDetails);
        when(jwtService.isTokenValid("invalid-token", userDetails))
                .thenReturn(false);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isNull();
        verify(filterChain).doFilter(request, response);
    }

    // An already authenticated request must not be authenticated again
    @Test
    void shouldNotAuthenticateUserAgainIfAlreadyAuthenticated() throws Exception {

        UsernamePasswordAuthenticationToken existingAuthentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

        SecurityContextHolder.getContext()
                .setAuthentication(existingAuthentication);

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer valid-token");
        when(jwtService.extractUsername("valid-token"))
                .thenReturn("hemang@example.com");

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isSameAs(existingAuthentication);
        verifyNoInteractions(userDetailsService);
        verify(filterChain).doFilter(request, response);
    }

    // Malformed tokens must be swallowed and the chain must continue
    @Test
    void shouldClearContextWhenTokenIsMalformed() throws Exception {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer malformed-token");
        when(jwtService.extractUsername("malformed-token"))
                .thenThrow(new MalformedJwtException("Invalid token"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isNull();
        verify(filterChain).doFilter(request, response);
    }

    // Tokens for deleted users must be rejected without failing the request
    @Test
    void shouldClearContextWhenUserDoesNotExist() throws Exception {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer valid-token");
        when(jwtService.extractUsername("valid-token"))
                .thenReturn("missing@example.com");
        when(userDetailsService.loadUserByUsername("missing@example.com"))
                .thenThrow(new UsernameNotFoundException("User not found"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isNull();
        verify(filterChain).doFilter(request, response);
    }

    // An empty bearer value must be handled as an invalid token
    @Test
    void shouldHandleEmptyBearerToken() throws Exception {

        when(request.getHeader("Authorization")).thenReturn("Bearer ");
        when(jwtService.extractUsername(""))
                .thenThrow(new IllegalArgumentException("Empty token"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isNull();
        verify(filterChain).doFilter(request, response);
    }
}
