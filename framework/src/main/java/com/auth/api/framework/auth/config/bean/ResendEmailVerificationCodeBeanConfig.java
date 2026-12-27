package com.auth.api.framework.auth.config.bean;

import com.auth.api.core.auth.application.port.in.emailVerification.GenerateEmailVerificationTokenUseCase;
import com.auth.api.core.auth.application.port.in.emailVerification.HashEmailVerificationTokenUseCase;
import com.auth.api.core.auth.application.port.in.emailVerification.ResendEmailVerificationCodeUseCase;
import com.auth.api.core.auth.application.port.out.EmailVerificationTokenPort;
import com.auth.api.core.auth.application.service.emailVerification.ResendEmailVerificationCodeService;
import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ResendEmailVerificationCodeBeanConfig {

    @Bean
    public ResendEmailVerificationCodeUseCase resendEmailVerificationCodeUseCase(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            EmailVerificationTokenPort emailVerificationTokenPort,
            GenerateEmailVerificationTokenUseCase generateEmailVerificationTokenUseCase,
            HashEmailVerificationTokenUseCase hashEmailVerificationTokenUseCase,
            EmailPort emailPort,
            EmailTemplateUseCase emailTemplateUseCase,
            TransactionManager transactionManager,
            TokenPolicy tokenPolicy
    ) {
        return new ResendEmailVerificationCodeService(
                userAuthenticationPersistencePort,
                emailVerificationTokenPort,
                generateEmailVerificationTokenUseCase,
                hashEmailVerificationTokenUseCase,
                emailPort,
                emailTemplateUseCase,
                transactionManager,
                tokenPolicy
        );
    }
}
