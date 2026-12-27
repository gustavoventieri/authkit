package com.auth.api.framework.auth.config.bean;

import com.auth.api.core.auth.application.port.in.accessToken.AuthenticateAccessTokenUseCase;
import com.auth.api.core.auth.application.port.in.accessToken.VerifyAccessTokenUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.service.accessToken.AuthenticateAccessTokenService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuthenticateAccessTokenBeanConfig {

    @Bean
    public AuthenticateAccessTokenUseCase authenticateAccessTokenUseCase(
            VerifyAccessTokenUseCase verifyAccessTokenUseCase,
            AccessTokenBlacklistPort accessTokenBlacklistPort
    ) {
        return new AuthenticateAccessTokenService(
                verifyAccessTokenUseCase,
                accessTokenBlacklistPort
        );
    }
}
