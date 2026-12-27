package com.auth.api.framework.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NoEmojiValidator implements ConstraintValidator<NoEmoji, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return !EmojiRanges.containsEmoji(value);
    }
}
