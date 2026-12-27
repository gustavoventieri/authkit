package com.auth.api.framework.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Recusa textos com emoji (ver {@link EmojiRanges}). */
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NoEmojiValidator.class)
public @interface NoEmoji {

    String message() default "Emoji are not allowed";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
