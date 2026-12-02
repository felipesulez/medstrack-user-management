package com.medstrack.Medstrack.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterUserDTOValidationTest {

    private static Validator validator;

    @BeforeAll
    static void init() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private RegisterUserDTO dtoWithPassword(String password) {
        RegisterUserDTO dto = new RegisterUserDTO();
        dto.setEmail("felipe@medstrack.com");
        dto.setName("Felipe");
        dto.setPassword(password);
        return dto;
    }

    @Test
    void passwordBetween8And72CharactersIsValid() {
        for (int length : new int[]{8, 20, 72}) {
            assertTrue(validator.validateProperty(dtoWithPassword("a".repeat(length)), "password").isEmpty(),
                    "length " + length + " should be valid");
        }
    }

    @Test
    void passwordShorterThan8OrLongerThan72IsInvalid() {
        assertFalse(validator.validateProperty(dtoWithPassword("a".repeat(7)), "password").isEmpty());
        assertFalse(validator.validateProperty(dtoWithPassword("a".repeat(73)), "password").isEmpty());
    }

    @Test
    void emailIsTrimmedAndLowercased() {
        RegisterUserDTO dto = new RegisterUserDTO();
        dto.setEmail("  Felipe@MedsTrack.COM ");
        assertEquals("felipe@medstrack.com", dto.getEmail());
        assertTrue(validator.validateProperty(dto, "email").isEmpty());
    }
}
