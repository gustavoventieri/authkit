package com.auth.api.core.access.application.service.permission;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PermissionCatalogServicesTest {

    private PermissionPersistencePort permissions;

    @BeforeEach
    void setUp() {
        permissions = mock(PermissionPersistencePort.class);
        when(permissions.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void namesAreNormalizedToLowerCase() {
        assertEquals("reports.read", PermissionDomain.create(" Reports.Read ").name());
        assertThrows(BusinessException.class, () -> PermissionDomain.create("1arts"));
        assertThrows(BusinessException.class, () -> PermissionDomain.create("with space"));
    }

    @Test
    void createRejectsDuplicates() {
        CreatePermissionService service = new CreatePermissionService(permissions);
        assertEquals("arts", service.execute("admin", "Arts").name());

        when(permissions.existsByName("arts")).thenReturn(true);
        assertThrows(BusinessException.class, () -> service.execute("admin", "arts"));
    }

    @Test
    void renameRejectsANameTakenByAnotherPermission() {
        when(permissions.findById(1L)).thenReturn(Optional.of(new PermissionDomain(1L, "arts")));
        when(permissions.existsByName("financial")).thenReturn(true);

        assertThrows(BusinessException.class,
                () -> new UpdatePermissionService(permissions).execute("admin", 1L, "financial"));
        assertEquals("design", new UpdatePermissionService(permissions).execute("admin", 1L, "Design").name());
    }

    @Test
    void deletingAnUnknownPermissionIsNotFound() {
        when(permissions.findById(9L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> new DeletePermissionService(permissions).execute("admin", 9L));
        verify(permissions, never()).deleteById(any());
    }
}
