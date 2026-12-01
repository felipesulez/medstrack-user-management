package com.medstrack.Medstrack.service;

import com.medstrack.Medstrack.dto.RegisterUserDTO;
import com.medstrack.Medstrack.exception.EmailAlreadyExistsException;
import com.medstrack.Medstrack.model.User;
import com.medstrack.Medstrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private RegisterUserDTO dto(String email) {
        RegisterUserDTO dto = new RegisterUserDTO();
        dto.setEmail(email);
        dto.setName("Ana");
        dto.setPassword("Secret123");
        return dto;
    }

    @Test
    void registerUser_savesUserWithEncodedPassword() {
        when(userRepository.findByEmail("ana@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Secret123")).thenReturn("hashed-value");

        userService.registerUser(dto("ana@example.com"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("ana@example.com", captor.getValue().getEmail());
        assertEquals("Ana", captor.getValue().getName());
        assertEquals("hashed-value", captor.getValue().getPassword());
    }

    @Test
    void registerUser_throwsWhenEmailAlreadyExists() {
        when(userRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(new User()));

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.registerUser(dto("ana@example.com")));

        verify(userRepository, never()).save(any(User.class));
    }
}
