package com.auth.api.framework.auth.adapter.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordPolicyTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @ValueSource(strings = {
            "short1!A",
            "Correct-Horse-1",
            "Abcdef1@",
    })
    void acceptsPasswordsThatMeetEveryRule(String password) {
        assertTrue(validator.validate(new SignUpRequestValidator("Jane Doe", "jane@example.com", password)).isEmpty());
        assertTrue(validator.validate(new ResetPasswordRequestValidator("jane@example.com", "123456", password)).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Abc1!",            // curta
            "abcdefg1!",        // sem maiúscula
            "ABCDEFG1!",        // sem minúscula
            "Abcdefgh!",        // sem número
            "Abcdefgh1",        // sem caractere especial
    })
    void rejectsPasswordsMissingARule(String password) {
        var violations = validator.validate(new SignUpRequestValidator("Jane Doe", "jane@example.com", password));
        assertEquals(1, violations.size());
        assertEquals(PasswordPolicy.MESSAGE, violations.iterator().next().getMessage());
    }

    @Test
    void rejectsPasswordsLongerThan255Characters() {
        String tooLong = "Aa1!" + "x".repeat(252);
        assertEquals(1, validator.validate(new ResetPasswordRequestValidator("jane@example.com", "123456", tooLong)).size());
    }
}
