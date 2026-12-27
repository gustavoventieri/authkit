package com.auth.api.core.access.application.service.permission;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.USER_ID;
import static com.auth.api.core.support.TestFixtures.activeUser;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserPermissionServicesTest {

    private static final PermissionDomain ARTS = new PermissionDomain(7L, "arts");

    private PermissionPersistencePort permissions;
    private UserAuthenticationPersistencePort users;

    @BeforeEach
    void setUp() {
        permissions = mock(PermissionPersistencePort.class);
        users = mock(UserAuthenticationPersistencePort.class);
        when(users.findById(USER_ID)).thenReturn(Optional.of(activeUser()));
        when(permissions.findByName("arts")).thenReturn(Optional.of(ARTS));
    }

    @Test
    void grantsAndRevokesByNormalizedName() {
        new GrantUserPermissionService(permissions, users).execute("admin", USER_ID, " Arts ");
        new RevokeUserPermissionService(permissions, users).execute("admin", USER_ID, "ARTS");

        verify(permissions).grantToUser(USER_ID, 7L);
        verify(permissions).revokeFromUser(USER_ID, 7L);
    }

    @Test
    void unknownPermissionOrUserIsNotFound() {
        when(permissions.findByName("ghost")).thenReturn(Optional.empty());
        when(users.findById("nobody")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> new GrantUserPermissionService(permissions, users).execute("admin", USER_ID, "ghost"));
        assertThrows(NotFoundException.class,
                () -> new GrantUserPermissionService(permissions, users).execute("admin", "nobody", "arts"));
        assertThrows(NotFoundException.class,
                () -> new ListUserPermissionsService(permissions, users).execute("nobody"));
        verify(permissions, never()).grantToUser(any(), any());
    }
}
