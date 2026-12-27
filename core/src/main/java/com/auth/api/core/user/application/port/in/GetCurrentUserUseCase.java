package com.auth.api.core.user.application.port.in;

import com.auth.api.core.user.application.dto.response.CurrentUserResponse;

public interface GetCurrentUserUseCase {
    CurrentUserResponse execute(String userId);
}
