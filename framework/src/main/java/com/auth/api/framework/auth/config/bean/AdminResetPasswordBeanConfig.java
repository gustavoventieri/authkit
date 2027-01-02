package com.auth.api.framework.auth.config.bean;

import com.auth.api.core.auth.application.port.in.password.AdminResetPasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.GenerateTemporaryPasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.out.MfaChallengePersistencePort;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.application.service.password.admin.AdminResetPasswordService;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminResetPasswordBeanConfig {

    @Bean
    public AdminResetPasswordUseCase adminResetPasswordUseCase(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            HashPasswordUseCase hashPasswordUseCase,
            GenerateTemporaryPasswordUseCase generateTemporaryPasswordUseCase,
            AccessTokenBlacklistPort accessTokenBlacklistPort,
            RefreshTokenPersistencePort refreshTokenPersistencePort,
            MfaChallengePersistencePort mfaChallengePersistencePort,
            TransactionManager transactionManager,
            EmailPort emailPort,
            EmailTemplateUseCase emailTemplateUseCase
    ) {
        return new AdminResetPasswordService(
                userAuthenticationPersistencePort,
                hashPasswordUseCase,
                generateTemporaryPasswordUseCase,
                accessTokenBlacklistPort,
                refreshTokenPersistencePort,
                mfaChallengePersistencePort,
                transactionManager,
                emailPort,
                emailTemplateUseCase
        );
    }
}
