package com.auth.api.core.auth.application.service.emailVerification;

import com.auth.api.core.auth.application.port.in.emailVerification.GenerateEmailVerificationTokenUseCase;
import com.auth.api.core.auth.application.port.in.emailVerification.HashEmailVerificationTokenUseCase;
import com.auth.api.core.auth.application.port.in.emailVerification.ResendEmailVerificationCodeUseCase;
import com.auth.api.core.auth.application.port.out.EmailVerificationTokenPort;
import com.auth.api.core.auth.domain.EmailVerificationTokenDomain;
import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.domain.UserDomain;

import java.time.LocalDateTime;

public class ResendEmailVerificationCodeService implements ResendEmailVerificationCodeUseCase {

    static final String MESSAGE = "If the account exists and is not verified yet, a new verification code has been sent.";

    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;
    private final EmailVerificationTokenPort emailVerificationTokenPort;
    private final GenerateEmailVerificationTokenUseCase generateEmailVerificationTokenUseCase;
    private final HashEmailVerificationTokenUseCase hashEmailVerificationTokenUseCase;
    private final EmailPort emailPort;
    private final EmailTemplateUseCase emailTemplateUseCase;
    private final TransactionManager transactionManager;
    private final TokenPolicy tokenPolicy;

    public ResendEmailVerificationCodeService(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            EmailVerificationTokenPort emailVerificationTokenPort,
            GenerateEmailVerificationTokenUseCase generateEmailVerificationTokenUseCase,
            HashEmailVerificationTokenUseCase hashEmailVerificationTokenUseCase,
            EmailPort emailPort,
            EmailTemplateUseCase emailTemplateUseCase,
            TransactionManager transactionManager,
            TokenPolicy tokenPolicy
    ) {
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
        this.emailVerificationTokenPort = emailVerificationTokenPort;
        this.generateEmailVerificationTokenUseCase = generateEmailVerificationTokenUseCase;
        this.hashEmailVerificationTokenUseCase = hashEmailVerificationTokenUseCase;
        this.emailPort = emailPort;
        this.emailTemplateUseCase = emailTemplateUseCase;
        this.transactionManager = transactionManager;
        this.tokenPolicy = tokenPolicy;
    }

    @Override
    public String execute(String email) {
        UserDomain user = userAuthenticationPersistencePort.findByEmail(email).orElse(null);

        if (user == null || user.isVerified() || sentRecently(user)) {
            return MESSAGE;
        }

        String otpCode = generateEmailVerificationTokenUseCase.execute();
        EmailVerificationTokenDomain token = EmailVerificationTokenDomain.create(
                user.id(),
                hashEmailVerificationTokenUseCase.execute(otpCode),
                tokenPolicy.emailCodeTtl()
        );

        // O código anterior deixa de valer: só o último enviado é aceito
        transactionManager.run(() -> {
            emailVerificationTokenPort.deleteByUserId(user.id());
            emailVerificationTokenPort.save(token);
        });

        emailPort.send(new EmailMessage(
                user.email(),
                "Verify your account",
                emailTemplateUseCase.buildVerificationEmail(otpCode)
        ));

        return MESSAGE;
    }

    private boolean sentRecently(UserDomain user) {
        LocalDateTime threshold = LocalDateTime.now().minus(tokenPolicy.emailCodeResendInterval());
        return emailVerificationTokenPort.findByUserId(user.id())
                .map(token -> token.createdAt().isAfter(threshold))
                .orElse(false);
    }
}
