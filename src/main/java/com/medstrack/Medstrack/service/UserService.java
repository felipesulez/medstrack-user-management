package com.medstrack.Medstrack.service;

import com.medstrack.Medstrack.dto.RegisterUserDTO;
import com.medstrack.Medstrack.exception.EmailAlreadyExistsException;
import com.medstrack.Medstrack.model.User;
import com.medstrack.Medstrack.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerUser(RegisterUserDTO dto) {

        // 1. Fast path: friendly error when the email is already registered
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email is already registered");
        }

        // 2. Map DTO to entity
        User user = new User();
        user.setEmail(dto.getEmail());
        user.setName(dto.getName());

        // 3. Encode password
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        // 4. Persist. The UNIQUE constraint is the real guarantee: two concurrent
        //    requests can both pass step 1, and the database rejects the second one.
        //    Input lengths are validated in the DTO, so a constraint violation here
        //    is treated as a duplicate email.
        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyExistsException("Email is already registered");
        }
    }
}
