package com.auth.api.framework.auth.utils.password;



import com.auth.api.framework.auth.adapter.dto.PasswordPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class BCryptProvider {

    private final BCryptPasswordEncoder encoder;

    public BCryptProvider(BCryptProperties properties) {
        this.encoder = new BCryptPasswordEncoder(properties.strength());
    }
    public String encode(String password) {
        return encoder.encode(password);
    }

    /** Senha acima de 72 bytes nunca confere: o BCrypt lançaria exceção e o login responderia 500. */
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || rawPassword.getBytes(StandardCharsets.UTF_8).length > PasswordPolicy.MAX_BYTES) {
            return false;
        }
        return encoder.matches(rawPassword, encodedPassword);
    }
}