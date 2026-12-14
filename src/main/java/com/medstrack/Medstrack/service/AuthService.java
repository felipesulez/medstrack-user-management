package com.medstrack.Medstrack.service;

import com.medstrack.Medstrack.dto.LoginRequestDTO;
import com.medstrack.Medstrack.dto.LoginResponse;
import com.medstrack.Medstrack.exception.InvalidCredentialsException;
import com.medstrack.Medstrack.model.User;
import com.medstrack.Medstrack.repository.UserRepository;
import com.medstrack.Medstrack.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    // Used to spend the same hashing time when the email does not exist,
    // so response time does not reveal which emails are registered.
    private final String dummyHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.dummyHash = passwordEncoder.encode("timing-equalizer-not-a-real-password");
    }

    public LoginResponse login(LoginRequestDTO dto) {
        Optional<User> found = userRepository.findByEmail(dto.getEmail());

        if (found.isEmpty()) {
            passwordEncoder.matches(dto.getPassword(), dummyHash);
            throw new InvalidCredentialsException();
        }

        User user = found.get();
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        JwtService.AccessToken token = jwtService.issue(user);
        return new LoginResponse(token.value(), "Bearer", token.expiresInSeconds());
    }
}
