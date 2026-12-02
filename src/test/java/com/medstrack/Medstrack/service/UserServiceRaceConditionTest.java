package com.medstrack.Medstrack.service;

import com.medstrack.Medstrack.dto.RegisterUserDTO;
import com.medstrack.Medstrack.exception.EmailAlreadyExistsException;
import com.medstrack.Medstrack.model.User;
import com.medstrack.Medstrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceRaceConditionTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    // Simulates two concurrent requests: the email check passes, but the
    // database UNIQUE constraint rejects the insert.
    @Test
    void duplicateInsertAfterPassingTheCheckBecomesEmailAlreadyExists() {
        RegisterUserDTO dto = new RegisterUserDTO();
        dto.setEmail("felipe@medstrack.com");
        dto.setName("Felipe");
        dto.setPassword("Password123");

        when(userRepository.findByEmail("felipe@medstrack.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Password123")).thenReturn("hash");
        when(userRepository.save(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThrows(EmailAlreadyExistsException.class, () -> userService.registerUser(dto));
    }
}
