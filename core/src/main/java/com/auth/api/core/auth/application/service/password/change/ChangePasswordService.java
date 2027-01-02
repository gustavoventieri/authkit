package com.auth.api.core.auth.application.service.password.change;

import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.application.port.in.password.ChangePasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.ComparePasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.auth.application.port.out.AccessTokenBlacklistPort;
import com.auth.api.core.auth.application.port.out.RefreshTokenPersistencePort;
import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.auth.application.port.in.sign.IssueAuthTokensUseCase;
import com.auth.api.core.user.domain.UserDomain;

import java.util.Optional;

public class ChangePasswordService implements ChangePasswordUseCase {

    static final String WRONG_CURRENT_PASSWORD = "Current password is incorrect";
    static final String SAME_PASSWORD = "New password must be different from the current one";

    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;
    private final ComparePasswordUseCase comparePasswordUseCase;
    private final HashPasswordUseCase hashPasswordUseCase;
    private final TransactionManager transactionManager;
    private final RefreshTokenPersistencePort refreshTokenPersistencePort;
    private final AccessTokenBlacklistPort accessTokenBlacklistPort;
    private final EmailPort emailPort;
    private final EmailTemplateUseCase emailTemplateUseCase;
    private final IssueAuthTokensUseCase issueAuthTokensUseCase;

    public ChangePasswordService(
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
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
        this.comparePasswordUseCase = comparePasswordUseCase;
        this.hashPasswordUseCase = hashPasswordUseCase;
        this.transactionManager = transactionManager;
        this.refreshTokenPersistencePort = refreshTokenPersistencePort;
        this.accessTokenBlacklistPort = accessTokenBlacklistPort;
        this.emailPort = emailPort;
        this.emailTemplateUseCase = emailTemplateUseCase;
        this.issueAuthTokensUseCase = issueAuthTokensUseCase;
    }

    @Override
    public Optional<AuthResponse> execute(
            String userId,
            String currentPassword,
            String newPassword,
            String currentSessionId,
            String ip,
            String device
    ) {
        UserDomain user = userAuthenticationPersistencePort.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!comparePasswordUseCase.execute(currentPassword, user.password())) {
            throw new BusinessException(WRONG_CURRENT_PASSWORD);
        }

        if (comparePasswordUseCase.execute(newPassword, user.password())) {
            throw new BusinessException(SAME_PASSWORD);
        }

        boolean wasTemporary = user.mustChangePassword();
        UserDomain updatedUser = user.updatePassword(hashPasswordUseCase.execute(newPassword));

        if (wasTemporary) {
            // Todos os tokens desta conta eram restritos à troca de senha (o admin revogou os anteriores ao
            // definir a temporária). Basta derrubar esta sessão: revogar o usuário inteiro bloquearia também
            // o token novo, emitido no mesmo segundo (a blacklist compara o iat em segundos).
            if (currentSessionId != null) accessTokenBlacklistPort.revokeSession(currentSessionId);
        } else {
            // Como na redefinição: a senha antiga pode estar comprometida, então ninguém fica logado com ela
            // (nem esta sessão). Blacklist antes do banco: se o Redis falhar, a senha não é trocada.
            accessTokenBlacklistPort.revokeAllForUser(updatedUser.id());
        }

        transactionManager.run(() -> {
            userAuthenticationPersistencePort.save(updatedUser);
            refreshTokenPersistencePort.revokeAllActiveByUserId(updatedUser.id());
        });

        // O envio é em segundo plano (não falha a troca)
        emailPort.send(new EmailMessage(
                updatedUser.email(),
                "Your password was changed",
                emailTemplateUseCase.buildPasswordChangedEmail(updatedUser.name())
        ));

        return wasTemporary ? Optional.of(issueAuthTokensUseCase.execute(updatedUser, ip, device)) : Optional.empty();
    }
}
