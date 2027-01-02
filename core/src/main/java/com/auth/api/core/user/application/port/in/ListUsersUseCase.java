package com.auth.api.core.user.application.port.in;

import com.auth.api.core.user.application.dto.UserPage;

public interface ListUsersUseCase {

    int MAX_PAGE_SIZE = 100;

    UserPage execute(String search, int page, int size);
}
