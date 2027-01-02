package com.auth.api.core.auth.application.service.password.admin;

import com.auth.api.core.auth.application.port.in.password.AdminResetPasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.GenerateTemporaryPasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.out.MfaChallengePersistencePort;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.domain.UserDomain;
import lombok.extern.slf4j.Slf4j;

import static com.auth.api.core.shared.util.ValidationUtils.requireNotBlank;

/**
 * Redefinição feita pelo admin (a pessoa esqueceu a senha e não consegue usar o "esqueci a senha").
 * O MFA continua como está: a senha nova sozinha não dá acesso.
 */
@Slf4j
public class AdminResetPasswordService implements AdminResetPasswordUseCase {

    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;
    private final HashPasswordUseCase hashPasswordUseCase;
    private final GenerateTemporaryPasswordUseCase generateTemporaryPasswordUseCase;
    private final AccessTokenBlacklistPort accessTokenBlacklistPort;
    private final RefreshTokenPersistencePort refreshTokenPersistencePort;
    private final MfaChallengePersistencePort mfaChallengePersistencePort;
    private final TransactionManager transactionManager;
    private final EmailPort emailPort;
    private final EmailTemplateUseCase emailTemplateUseCase;

    public AdminResetPasswordService(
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
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
        this.hashPasswordUseCase = hashPasswordUseCase;
        this.generateTemporaryPasswordUseCase = generateTemporaryPasswordUseCase;
        this.accessTokenBlacklistPort = accessTokenBlacklistPort;
        this.refreshTokenPersistencePort = refreshTokenPersistencePort;
        this.mfaChallengePersistencePort = mfaChallengePersistencePort;
        this.transactionManager = transactionManager;
        this.emailPort = emailPort;
        this.emailTemplateUseCase = emailTemplateUseCase;
    }

    @Override
    public String execute(String adminUserId, String targetUserId) {
        requireNotBlank(adminUserId, "Admin is required");
        requireNotBlank(targetUserId, "User id is required");
        // A própria senha se troca em /me/password, que pede a senha atual
        if (adminUserId.equals(targetUserId)) {
            throw new BusinessException("Admins cannot reset their own password. Use change password instead");
        }

        UserDomain user = userAuthenticationPersistencePort.findById(targetUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        String temporaryPassword = generateTemporaryPasswordUseCase.execute();
        UserDomain updated = user.assignTemporaryPassword(hashPasswordUseCase.execute(temporaryPassword));

        // Como na troca de senha: ninguém continua logado com a senha antiga. Blacklist antes do banco:
        // se o Redis falhar, a senha não é trocada.
        accessTokenBlacklistPort.revokeAllForUser(user.id());
        transactionManager.run(() -> {
            userAuthenticationPersistencePort.save(updated);
            refreshTokenPersistencePort.revokeAllActiveByUserId(user.id());
            mfaChallengePersistencePort.deleteByUserId(user.id());
        });

        log.warn("AUDIT password_reset_by_admin admin={} user={}", adminUserId, user.id());
        emailPort.send(new EmailMessage(
                user.email(),
                "Your password was changed",
                emailTemplateUseCase.buildPasswordChangedEmail(user.name())
        ));
        return temporaryPassword;
    }
}
