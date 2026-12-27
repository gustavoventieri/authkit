package com.auth.api.framework.auth.utils.password;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BCryptProviderTest {

    private final BCryptProvider provider = new BCryptProvider(new BCryptProperties(4));

    @Test
    void passwordLongerThanBcryptLimitDoesNotMatchInsteadOfFailing() {
        String hash = provider.encode("Correct-Horse-1");

        assertTrue(provider.matches("Correct-Horse-1", hash));
        assertDoesNotThrow(() -> provider.matches("Aa1!" + "x".repeat(200), hash));
        assertFalse(provider.matches("Aa1!" + "x".repeat(200), hash));
    }
}
