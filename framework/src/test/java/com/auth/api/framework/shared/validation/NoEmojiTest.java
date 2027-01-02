package com.auth.api.framework.shared.validation;

import com.auth.api.framework.access.adapter.dto.LinkRequestValidator;
import com.auth.api.framework.auth.adapter.dto.SignInRequestValidator;
import com.auth.api.framework.auth.adapter.dto.SignUpRequestValidator;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class NoEmojiTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @ValueSource(strings = {"😀", "Ana 🔐", "🇧🇷", "1️⃣", "❤", "©", "™", "★"})
    void detectsEmoji(String value) {
        assertTrue(EmojiRanges.containsEmoji(value));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Jane Doe", "José da Conceição", "Correct-Horse-1", "€ 10,00 @ 50%", ""})
    void acceptsRegularText(String value) {
        assertFalse(EmojiRanges.containsEmoji(value));
    }

    @Test
    void everyTextFieldRejectsEmoji() {
        assertEquals(1, validator.validate(new SignUpRequestValidator("Jane 😀", "jane@example.com", "Correct-Horse-1")).size());
        assertEquals(1, validator.validate(new SignInRequestValidator("jane@example.com", "Correct-Horse-1😀")).size());
        assertEquals(1, validator.validate(
                new LinkRequestValidator("Links", "https://example.com", "Our tools 🚀", null, true, Set.of(), Set.of())).size());
        assertEquals(1, validator.validate(
                new LinkRequestValidator("Links", "https://example.com", null, null, true, Set.of("USER😀"), Set.of())).size());
    }

    @Test
    void messageIsClear() {
        var violation = validator.validate(new SignUpRequestValidator("Jane 😀", "jane@example.com", "Correct-Horse-1")).iterator().next();
        assertEquals("Emoji are not allowed", violation.getMessage());
    }
}
