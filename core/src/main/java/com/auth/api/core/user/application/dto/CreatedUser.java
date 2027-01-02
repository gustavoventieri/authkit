package com.auth.api.core.user.application.dto;

import com.auth.api.core.user.domain.UserDomain;

/** Conta criada por um admin e a senha temporária dela, que só existe nesta resposta (o banco guarda o hash). */
public record CreatedUser(UserDomain user, String temporaryPassword) {
}
