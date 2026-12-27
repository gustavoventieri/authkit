package com.auth.api.core.auth.application.service.sign;

import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.auth.application.dto.response.MfaChallengeResponse;
import com.auth.api.core.auth.application.port.in.mfa.IssueMfaChallengeUseCase;
import com.auth.api.core.auth.application.port.in.password.ComparePasswordUseCase;
import com.auth.api.core.auth.application.port.in.sign.SignInUseCase;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.domain.UserDomain;

import java.util.UUID;

/**
 * Primeira etapa do login. A senha correta NÃO gera sessão: gera um desafio MFA
 * (setup do TOTP ou verificação do código), já que o MFA é obrigatório.
 */
public class SignInService implements SignInUseCase {

    private static final String INVALID_CREDENTIALS = "Email or Password Invalid";

    private final UserAuthenticationPersistencePort userAuthenticationPort;
    private final ComparePasswordUseCase comparePasswordUseCase;
    private final IssueMfaChallengeUseCase issueMfaChallengeUseCase;
    private final HashPasswordUseCase hashPasswordUseCase;
    // Hash descartável, gerado com o mesmo custo do BCrypt real: e-mail inexistente leva o mesmo tempo
    private final String dummyPasswordHash;

    public SignInService(
            UserAuthenticationPersistencePort userAuthenticationPort,
            ComparePasswordUseCase comparePasswordUseCase,
            IssueMfaChallengeUseCase issueMfaChallengeUseCase,
            HashPasswordUseCase hashPasswordUseCase
    ) {
        this.userAuthenticationPort = userAuthenticationPort;
        this.comparePasswordUseCase = comparePasswordUseCase;
        this.issueMfaChallengeUseCase = issueMfaChallengeUseCase;
        this.hashPasswordUseCase = hashPasswordUseCase;
        this.dummyPasswordHash = hashPasswordUseCase.execute(UUID.randomUUID().toString());
    }

    @Override
    public MfaChallengeResponse execute(String email, String password) {

        UserDomain userDomain = userAuthenticationPort.findByEmail(email).orElse(null);

        // A senha é conferida antes de qualquer status da conta: sem ela, a resposta é sempre a
        // mesma (e no mesmo tempo), exista o e-mail ou não
        String hash = userDomain != null ? userDomain.password() : dummyPasswordHash;
        if (!comparePasswordUseCase.execute(password, hash) || userDomain == null) {
            throw new NotFoundException(INVALID_CREDENTIALS);
        }

        if (!userDomain.isVerified()) throw new BusinessException("Email not verified yet");

        if (!userDomain.isActive()) throw new BusinessException("User not Active");

        // Se o MFA estiver PENDING, o setup exigirá também um código do e-mail
        return issueMfaChallengeUseCase.execute(userDomain, false);
    }
}
