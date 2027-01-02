package com.auth.api.core.user.application.service;

import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.auth.application.port.in.password.GenerateTemporaryPasswordUseCase;
import com.auth.api.core.auth.application.port.in.password.HashPasswordUseCase;
import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailTemplateUseCase;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.transaction.TransactionManager;
import com.auth.api.core.user.application.dto.CreatedUser;
import com.auth.api.core.user.application.port.in.CreateUserByAdminUseCase;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.domain.UserDomain;
import lombok.extern.slf4j.Slf4j;

import java.util.Locale;

import static com.auth.api.core.shared.util.ValidationUtils.requireNotBlank;

/**
 * Cria uma conta no lugar do cadastro público. A senha é gerada aqui e devolvida uma única vez para o admin
 * repassar; no primeiro acesso a pessoa configura o MFA e em seguida troca essa senha.
 */
@Slf4j
public class CreateUserByAdminService implements CreateUserByAdminUseCase {

    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;
    private final RolePersistencePort rolePersistencePort;
    private final HashPasswordUseCase hashPasswordUseCase;
    private final GenerateTemporaryPasswordUseCase generateTemporaryPasswordUseCase;
    private final TransactionManager transactionManager;
    private final EmailPort emailPort;
    private final EmailTemplateUseCase emailTemplateUseCase;

    public CreateUserByAdminService(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            RolePersistencePort rolePersistencePort,
            HashPasswordUseCase hashPasswordUseCase,
            GenerateTemporaryPasswordUseCase generateTemporaryPasswordUseCase,
            TransactionManager transactionManager,
            EmailPort emailPort,
            EmailTemplateUseCase emailTemplateUseCase
    ) {
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
        this.rolePersistencePort = rolePersistencePort;
        this.hashPasswordUseCase = hashPasswordUseCase;
        this.generateTemporaryPasswordUseCase = generateTemporaryPasswordUseCase;
        this.transactionManager = transactionManager;
        this.emailPort = emailPort;
        this.emailTemplateUseCase = emailTemplateUseCase;
    }

    @Override
    public CreatedUser execute(String adminUserId, String name, String email, String role) {
        requireNotBlank(adminUserId, "Admin is required");
        requireNotBlank(name, "Name is required");
        requireNotBlank(email, "Email is required");

        String normalizedEmail = email.trim();
        if (userAuthenticationPersistencePort.findByEmail(normalizedEmail).isPresent()) {
            throw new BusinessException("Email already registered");
        }

        String roleName = role == null || role.isBlank() ? RoleDomain.USER : role.trim().toUpperCase(Locale.ROOT);
        RoleDomain roleDomain = rolePersistencePort.findByName(roleName)
                .orElseThrow(() -> new BusinessException("Role not found"));

        String temporaryPassword = generateTemporaryPasswordUseCase.execute();
        UserDomain user = UserDomain.createByAdmin(name, normalizedEmail, hashPasswordUseCase.execute(temporaryPassword), roleDomain);
        transactionManager.run(() -> userAuthenticationPersistencePort.save(user));

        log.warn("AUDIT user_created admin={} user={} role={}", adminUserId, user.id(), roleDomain.name());
        // Só as instruções: a senha temporária vai pelo admin, nunca por e-mail. Envio em segundo plano
        emailPort.send(new EmailMessage(
                user.email(),
                "Your account is ready",
                emailTemplateUseCase.buildAccountCreatedEmail(user.name())
        ));
        return new CreatedUser(user, temporaryPassword);
    }
}
