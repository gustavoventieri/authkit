package com.auth.api.core.user.application.service;

import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.user.application.dto.UserPage;
import com.auth.api.core.user.application.port.in.ListUsersUseCase;
import com.auth.api.core.user.application.port.out.UserListingPersistencePort;

public class ListUsersService implements ListUsersUseCase {

    private final UserListingPersistencePort userListingPersistencePort;

    public ListUsersService(UserListingPersistencePort userListingPersistencePort) {
        this.userListingPersistencePort = userListingPersistencePort;
    }

    @Override
    public UserPage execute(String search, int page, int size) {
        if (page < 0) throw new BusinessException("Page must be zero or greater");
        if (size < 1 || size > MAX_PAGE_SIZE) throw new BusinessException("Page size must be between 1 and " + MAX_PAGE_SIZE);

        String normalized = search == null || search.isBlank() ? null : search.trim();
        return userListingPersistencePort.search(normalized, page, size);
    }
}
