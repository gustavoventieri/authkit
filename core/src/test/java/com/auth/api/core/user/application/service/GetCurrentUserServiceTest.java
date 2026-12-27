package com.auth.api.core.user.application.service;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.dto.response.CurrentUserResponse;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.USER_ID;
import static com.auth.api.core.support.TestFixtures.activeUser;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetCurrentUserServiceTest {

    private final UserAuthenticationPersistencePort users = mock(UserAuthenticationPersistencePort.class);
    private final PermissionPersistencePort permissions = mock(PermissionPersistencePort.class);
    private final GetCurrentUserService service = new GetCurrentUserService(users, permissions);

    @Test
    void returnsTheUserWithRoleAndCurrentPermissions() {
        when(users.findById(USER_ID)).thenReturn(Optional.of(activeUser()));
        when(permissions.findByUserId(USER_ID)).thenReturn(List.of(new PermissionDomain(1L, "arts")));

        CurrentUserResponse me = service.execute(USER_ID);

        assertEquals("Jane Doe", me.name());
        assertEquals("jane@example.com", me.email());
        assertEquals("USER", me.role());
        assertEquals(List.of("arts"), me.permissions());
    }

    @Test
    void deletedUserIsNotFound() {
        when(users.findById("ghost")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.execute("ghost"));
    }
}
