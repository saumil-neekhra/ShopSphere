package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.SignupRequest;
import com.shopsphere.auth.dto.LoginRequest;
import com.shopsphere.auth.dto.AuthResponse;
import com.shopsphere.auth.model.User;
import com.shopsphere.auth.repository.UserRepository;
import com.shopsphere.auth.repository.RefreshTokenRepository;
import com.shopsphere.common.enums.Role;
import com.shopsphere.common.exception.ConflictException;
import com.shopsphere.common.exception.UnauthorizedException;
import com.shopsphere.common.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private RabbitMQPublisher rabbitPublisher;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void signupRequest_Success() {
        SignupRequest request = new SignupRequest();
        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());

        authService.signupRequest(request);

        verify(rabbitPublisher, times(1)).publishSignupOtp(eq("test@example.com"), anyString());
        verify(userRepository, times(1)).save(any());
    }

    @Test
    void signupRequest_UserAlreadyExists() {
        SignupRequest request = new SignupRequest();
        request.setEmail("test@example.com");
        when(userRepository.findByEmail(any())).thenReturn(Optional.of(new User()));

        assertThrows(ConflictException.class, () -> authService.signupRequest(request));
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("password123");

        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("hashedPassword")
                .role(Role.CUSTOMER)
                .isActive(true)
                .build();

        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(any(), any())).thenReturn(true);
        when(jwtUtil.generateToken(any(), any(), any())).thenReturn("mockToken");

        AuthResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("mockToken", response.getAccessToken());
        verify(jwtUtil, times(1)).generateToken(any(), any(), any());
    }

    @Test
    void login_InvalidCredentials() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("wrongpassword");

        User user = User.builder()
                .password("hashedPassword")
                .isActive(true)
                .build();

        when(userRepository.findByEmail(any())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(any(), any())).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> authService.login(request));
    }
}
