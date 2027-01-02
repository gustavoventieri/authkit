    package com.auth.api.framework.user.adapter.port.out.persistence;

    import com.auth.api.core.shared.enumerated.MfaStatus;
    import com.auth.api.framework.access.adapter.port.out.persistence.entity.RoleEntity;
    import jakarta.persistence.*;
    import lombok.*;
    import org.hibernate.annotations.ColumnDefault;

    import java.time.LocalDateTime;

    @Entity
    @Table(name = "tb_users")
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public class UserEntity {

        @Id
        private String id;

        @Column(nullable = false, length = 100)
        private String name;

        @Column(nullable = false, unique = true, length = 255)
        private String email;

        @Column(nullable = false)
        private String password;

        // EAGER: a role vai no JWT em todo login/refresh
        @ManyToOne(fetch = FetchType.EAGER, optional = false)
        @JoinColumn(name = "role_id", nullable = false)
        private RoleEntity role;

        @Column(name = "is_verified", nullable = false)
        private boolean verified;

        @Column(name = "is_active", nullable = false)
        private boolean active;

        // DEFAULT 'PENDING' permite que o ddl-auto adicione a coluna em tabelas que já têm usuários.
        @Enumerated(EnumType.STRING)
        @ColumnDefault("'PENDING'")
        @Column(name = "mfa_status", nullable = false, length = 20)
        private MfaStatus mfaStatus;

        @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;

        @Column(name = "updated_at", nullable = false)
        private LocalDateTime updatedAt;

        // Lock otimista: o save grava a linha inteira; sem isso, duas operações concorrentes
        // (ex.: reset de senha + confirmação do MFA) podiam sobrescrever uma à outra.
        // DEFAULT 0 garante que usuários já existentes recebam versão ao adicionar a coluna.
        @Version
        @ColumnDefault("0")
        private Long version;

        // Senha temporária (definida por um admin): a API bloqueia quase tudo até ela ser trocada
        @ColumnDefault("false")
        @Column(name = "must_change_password", nullable = false)
        private boolean mustChangePassword;
    }