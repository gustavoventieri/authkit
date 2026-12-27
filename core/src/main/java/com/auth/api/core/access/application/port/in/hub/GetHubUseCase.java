package com.auth.api.core.access.application.port.in.hub;

import com.auth.api.core.access.domain.LinkDomain;

import java.util.List;

public interface GetHubUseCase {

    /**
     * Links que o usuário pode acessar. Lê role e permissions do banco (não do token), então
     * mudanças feitas por um admin aparecem na hora.
     */
    List<LinkDomain> execute(String userId);
}
