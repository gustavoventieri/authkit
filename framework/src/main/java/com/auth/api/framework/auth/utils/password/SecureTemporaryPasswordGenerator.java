package com.auth.api.framework.auth.utils.password;

import com.auth.api.core.auth.application.port.in.password.GenerateTemporaryPasswordUseCase;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 20 caracteres de um SecureRandom, com ao menos uma maiúscula, uma minúscula, um número e um símbolo
 * (PasswordPolicy). Sem caracteres parecidos (0/O, 1/l/I) para a pessoa conseguir digitar o que recebeu.
 */
@Component
public class SecureTemporaryPasswordGenerator implements GenerateTemporaryPasswordUseCase {

    static final int LENGTH = 20;
    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijkmnpqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String SYMBOLS = "!@#$%&*-_=+?";
    private static final String ALL = UPPER + LOWER + DIGITS + SYMBOLS;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String execute() {
        List<Character> chars = new ArrayList<>(LENGTH);
        chars.add(pick(UPPER));
        chars.add(pick(LOWER));
        chars.add(pick(DIGITS));
        chars.add(pick(SYMBOLS));
        while (chars.size() < LENGTH) chars.add(pick(ALL));
        Collections.shuffle(chars, random);

        StringBuilder password = new StringBuilder(LENGTH);
        chars.forEach(password::append);
        return password.toString();
    }

    private char pick(String source) {
        return source.charAt(random.nextInt(source.length()));
    }
}
