package com.auth.api.core.access.application.service.role;

import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.auth.api.core.support.TestFixtures.USER_ID;
import static com.auth.api.core.support.TestFixtures.activeUser;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class RoleServicesTest {

    private static final RoleDomain ADMIN = new RoleDomain(1L, RoleDomain.ADMIN);
    private static final RoleDomain EDITOR = new RoleDomain(3L, "EDITOR");

    private RolePersistencePort roles;
    private UserAuthenticationPersistencePort users;

    @BeforeEach
    void setUp() {
        roles = mock(RolePersistencePort.class);
        users = mock(UserAuthenticationPersistencePort.class);
        when(roles.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createNormalizesTheNameAndRejectsDuplicates() {
        CreateRoleService service = new CreateRoleService(roles);

        assertEquals("EDITOR", service.execute("admin", " editor ").name());

        when(roles.existsByName("EDITOR")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.execute("admin", "editor"));
    }

    @Test
    void systemRolesCannotBeRenamedOrDeleted() {
        when(roles.findById(1L)).thenReturn(Optional.of(ADMIN));

        assertThrows(BusinessException.class, () -> new UpdateRoleService(roles).execute("admin", 1L, "ROOT"));
        assertThrows(BusinessException.class, () -> new DeleteRoleService(roles).execute("admin", 1L));
        verify(roles, never()).save(any());
        verify(roles, never()).deleteById(any());
    }

    @Test
    void roleInUseCannotBeDeleted() {
        when(roles.findById(3L)).thenReturn(Optional.of(EDITOR));
        when(roles.isAssignedToAnyUser(3L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> new DeleteRoleService(roles).execute("admin", 3L));
        verify(roles, never()).deleteById(any());
    }

    @Test
    void unusedCustomRoleIsDeleted() {
        when(roles.findById(3L)).thenReturn(Optional.of(EDITOR));

        new DeleteRoleService(roles).execute("admin", 3L);

        verify(roles).deleteById(3L);
    }

    @Test
    void assignsTheRoleToAnotherUser() {
        when(roles.findByName("EDITOR")).thenReturn(Optional.of(EDITOR));
        when(users.findById(USER_ID)).thenReturn(Optional.of(activeUser()));

        new AssignUserRoleService(roles, users).execute("admin", USER_ID, "editor");

        verify(users).save(argThat(user -> user.role().equals(EDITOR)));
    }

    @Test
    void adminsCannotChangeTheirOwnRole() {
        assertThrows(BusinessException.class,
                () -> new AssignUserRoleService(roles, users).execute(USER_ID, USER_ID, "USER"));
        verifyNoInteractions(users);
    }

    @Test
    void unknownRoleIsNotFound() {
        when(roles.findByName("GHOST")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> new AssignUserRoleService(roles, users).execute("admin", USER_ID, "ghost"));
    }
}
