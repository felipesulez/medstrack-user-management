package com.medstrack.Medstrack.controller;

import com.medstrack.Medstrack.dto.MeResponse;
import com.medstrack.Medstrack.exception.InvalidCredentialsException;
import com.medstrack.Medstrack.model.User;
import com.medstrack.Medstrack.repository.UserRepository;
import com.medstrack.Medstrack.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class MeController {

    private final UserRepository userRepository;

    public MeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // The user always comes from the token, never from the request.
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MeResponse>> me(@AuthenticationPrincipal Jwt jwt) {
        User user = userRepository.findById(Long.parseLong(jwt.getSubject()))
                .orElseThrow(InvalidCredentialsException::new);
        return ResponseEntity.ok(ApiResponse.success("OK", new MeResponse(user.getId(), user.getName(), user.getEmail())));
    }
}
