package com.auth.api.framework.auth.config.bean;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.in.accessToken.GenerateAccessTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.HashRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.RenewRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.auth.application.service.refreshToken.RenewRefreshTokenService;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RefreshTokenBeanConfig {

    @Bean
    public RenewRefreshTokenUseCase refreshTokenUseCaseConfigBean(
            RefreshTokenPersistencePort refreshTokenRepositoryPort,
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            GenerateAccessTokenUseCase generateAccessTokenUseCase,
            HashRefreshTokenUseCase hashRefreshTokenUseCase,
            AccessTokenBlacklistPort accessTokenBlacklistPort,
            PermissionPersistencePort permissionPersistencePort
    ){
        return new RenewRefreshTokenService(
                refreshTokenRepositoryPort,
                userAuthenticationPersistencePort,
                generateAccessTokenUseCase,
                hashRefreshTokenUseCase,
                accessTokenBlacklistPort,
                permissionPersistencePort
        );
    }
}
