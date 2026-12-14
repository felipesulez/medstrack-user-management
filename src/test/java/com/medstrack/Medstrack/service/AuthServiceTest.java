package com.medstrack.Medstrack.service;

import com.medstrack.Medstrack.dto.LoginRequestDTO;
import com.medstrack.Medstrack.dto.LoginResponse;
import com.medstrack.Medstrack.exception.InvalidCredentialsException;
import com.medstrack.Medstrack.model.User;
import com.medstrack.Medstrack.repository.UserRepository;
import com.medstrack.Medstrack.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private LoginRequestDTO request(String email, String password) {
        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setEmail(email);
        dto.setPassword(password);
        return dto;
    }

    @Test
    void returnsBearerTokenWhenCredentialsAreValid() {
        User user = new User();
        user.setEmail("felipe@medstrack.com");
        user.setPassword("stored-hash");

        when(userRepository.findByEmail("felipe@medstrack.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "stored-hash")).thenReturn(true);
        when(jwtService.issue(user)).thenReturn(new JwtService.AccessToken("token-value", 900));

        LoginResponse response = authService.login(request("Felipe@Medstrack.com ", "Password123"));

        assertEquals("token-value", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(900, response.expiresIn());
    }

    @Test
    void rejectsWrongPasswordWithoutIssuingToken() {
        User user = new User();
        user.setPassword("stored-hash");

        when(userRepository.findByEmail("felipe@medstrack.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "stored-hash")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(request("felipe@medstrack.com", "wrong-password")));
        verify(jwtService, never()).issue(any(User.class));
    }

    @Test
    void rejectsUnknownEmailWithoutIssuingToken() {
        when(userRepository.findByEmail("nobody@medstrack.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(request("nobody@medstrack.com", "Password123")));
        verify(jwtService, never()).issue(any(User.class));
    }
}
