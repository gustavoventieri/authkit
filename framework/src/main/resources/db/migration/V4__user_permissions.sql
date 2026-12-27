-- Permissions concedidas diretamente a cada usuário (um usuário pode ter várias).

CREATE TABLE tb_user_permissions (
    user_id       VARCHAR(255) NOT NULL,
    permission_id BIGINT       NOT NULL,
    CONSTRAINT tb_user_permissions_pkey PRIMARY KEY (user_id, permission_id),
    CONSTRAINT fk_user_permissions_user FOREIGN KEY (user_id) REFERENCES tb_users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_permissions_permission FOREIGN KEY (permission_id) REFERENCES tb_permissions (id) ON DELETE CASCADE
);

CREATE INDEX idx_user_permissions_permission_id ON tb_user_permissions (permission_id);
