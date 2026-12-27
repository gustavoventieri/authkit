package com.auth.api.framework.auth.config.bean;

import com.auth.api.core.auth.domain.TokenPolicy;
import com.auth.api.framework.auth.config.properties.TokenProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TokenPolicyBeanConfig {

    @Bean
    public TokenPolicy tokenPolicy(TokenProperties properties) {
        return new TokenPolicy(
                properties.sessionExpiration(),
                properties.mfaChallengeExpiration(),
                properties.mfaChallengeMaxAttempts(),
                properties.emailCodeExpiration(),
                properties.emailCodeResendInterval()
        );
    }
}
