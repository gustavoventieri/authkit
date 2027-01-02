package com.auth.api.core.shared.email;

public interface EmailTemplateUseCase {
    String buildVerificationEmail(String otpCode);
    String buildResetPasswordEmail(String otpCode);
    String buildPasswordChangedEmail(String name);
    String buildMfaEnabledEmail(String name);
    String buildMfaResetEmail(String name);
    String buildMfaSetupCodeEmail(String name, String otpCode);
    /** Boas-vindas de uma conta criada por um admin: explica o primeiro acesso, sem a senha. */
    String buildAccountCreatedEmail(String name);

    String buildNewLoginEmail(
            String name,
            String device,
            String ip,
            String dateTime
    );
}
