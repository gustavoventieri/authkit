-- Contas criadas ou com senha redefinida por um admin recebem uma senha temporária: a pessoa precisa
-- trocá-la logo depois de configurar o MFA. Contas existentes continuam como estão.

ALTER TABLE tb_users ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE;
