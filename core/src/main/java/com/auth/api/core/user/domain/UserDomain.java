package com.auth.api.core.user.domain;

import com.auth.api.core.shared.enumerated.MfaStatus;
import com.auth.api.core.access.domain.RoleDomain;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;

@Builder(toBuilder = true)
public record UserDomain(
        String id,
        String name,
        String email,
        String password,
        RoleDomain role,
        boolean isVerified,
        boolean isActive,
        MfaStatus mfaStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        /** Versão para lock otimista (null = ainda não persistido). */
        Long version,
        /** Senha temporária (criada ou redefinida por um admin): precisa ser trocada antes de usar a conta. */
        boolean mustChangePassword
) {

    public static UserDomain create(
            String name,
            String email,
            String hashedPassword,
            RoleDomain defaultRole
    ) {
        LocalDateTime now = LocalDateTime.now();

        return UserDomain.builder()
                .id(UUID.randomUUID().toString())
                .name(formatName(name))
                .email(email)
                .password(hashedPassword)
                .role(defaultRole)
                .isVerified(false)
                .isActive(true)
                .mfaStatus(MfaStatus.PENDING)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    /**
     * Conta criada por um admin: o e-mail já é confiável (veio do admin) e a senha é temporária,
     * então a pessoa precisa trocá-la logo depois de configurar o MFA.
     */
    public static UserDomain createByAdmin(String name, String email, String hashedTemporaryPassword, RoleDomain role) {
        return create(name, email, hashedTemporaryPassword, role).toBuilder()
                .isVerified(true)
                .mustChangePassword(true)
                .build();
    }

    public boolean isActiveAndVerified() {
        return isActive && isVerified;
    }

    public boolean isMfaEnabled() {
        return mfaStatus == MfaStatus.ENABLED;
    }

    public UserDomain enableMfa() {
        return touch().mfaStatus(MfaStatus.ENABLED).build();
    }

    /** Volta o usuário para PENDING: no próximo login ele terá que vincular um novo autenticador. */
    public UserDomain resetMfa() {
        return touch().mfaStatus(MfaStatus.PENDING).build();
    }

    public UserDomain verify() {
        return touch().isVerified(true).build();
    }

    public UserDomain inactivate() {
        return touch().isActive(false).build();
    }

    public UserDomain updateRegistration(String name, String hashedPassword) {
        return touch()
                .name(formatName(name))
                .password(hashedPassword)
                .build();
    }

    public UserDomain changeRole(RoleDomain newRole) {
        return touch().role(newRole).build();
    }

    /** Senha escolhida pela própria pessoa (troca ou redefinição): deixa de ser temporária. */
    public UserDomain updatePassword(String hashedPassword) {
        return touch().password(hashedPassword).mustChangePassword(false).build();
    }

    /** Senha temporária definida por um admin: precisa ser trocada no próximo acesso. */
    public UserDomain assignTemporaryPassword(String hashedTemporaryPassword) {
        return touch().password(hashedTemporaryPassword).mustChangePassword(true).build();
    }

    private UserDomainBuilder touch() {
        return this.toBuilder().updatedAt(LocalDateTime.now());
    }

    private static String formatName(String name) {
        return Arrays.stream(name.trim().toLowerCase().split("\\s+"))
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
