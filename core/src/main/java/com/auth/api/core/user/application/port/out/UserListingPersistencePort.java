package com.auth.api.core.user.application.port.out;

import com.auth.api.core.user.application.dto.UserPage;

public interface UserListingPersistencePort {

    /**
     * Usuários mais recentes primeiro.
     *
     * @param search parte do nome ou do e-mail, sem diferenciar maiúsculas; null lista todos
     */
    UserPage search(String search, int page, int size);
}
