package com.auth.api.framework.auth.config.bean;

import com.auth.api.core.auth.application.port.in.password.ChangePasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.ComparePasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.auth.application.port.in.sign.IssueAuthTokensUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.application.service.password.change.ChangePasswordService;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChangePasswordBeanConfig {

    @Bean
    public ChangePasswordUseCase changePasswordUseCase(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            ComparePasswordUseCase comparePasswordUseCase,
            HashPasswordUseCase hashPasswordUseCase,
            TransactionManager transactionManager,
            RefreshTokenPersistencePort refreshTokenPersistencePort,
            AccessTokenBlacklistPort accessTokenBlacklistPort,
            EmailPort emailPort,
            EmailTemplateUseCase emailTemplateUseCase,
            IssueAuthTokensUseCase issueAuthTokensUseCase
    ) {
        return new ChangePasswordService(
                userAuthenticationPersistencePort,
                comparePasswordUseCase,
                hashPasswordUseCase,
                transactionManager,
                refreshTokenPersistencePort,
                accessTokenBlacklistPort,
                emailPort,
                emailTemplateUseCase,
                issueAuthTokensUseCase
        );
    }
}
