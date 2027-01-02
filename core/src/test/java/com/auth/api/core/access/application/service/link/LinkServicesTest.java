package com.auth.api.core.access.application.service.link;

import com.auth.api.core.access.application.dto.command.LinkCommand;
import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LinkServicesTest {

    private LinkPersistencePort links;
    private RolePersistencePort roles;
    private PermissionPersistencePort permissions;
    private LinkTargetsResolver resolver;

    @BeforeEach
    void setUp() {
        links = mock(LinkPersistencePort.class);
        roles = mock(RolePersistencePort.class);
        permissions = mock(PermissionPersistencePort.class);
        resolver = new LinkTargetsResolver(roles, permissions);
        when(links.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(roles.findByName("USER")).thenReturn(Optional.of(new RoleDomain(2L, "USER")));
        when(permissions.findByName("financial")).thenReturn(Optional.of(new PermissionDomain(1L, "financial")));
    }

    @Test
    void createNormalizesRoleAndPermissionNames() {
        LinkDomain link = new CreateLinkService(links, resolver).execute("admin", new LinkCommand(
                "Portal", "https://portal.com", null, null, true, Set.of("user"), Set.of("Financial")));

        assertEquals(Set.of("USER"), link.roles());
        assertEquals(Set.of("financial"), link.permissions());
    }

    @Test
    void unknownRoleOrPermissionIsRejectedBeforeSaving() {
        when(roles.findByName("GHOST")).thenReturn(Optional.empty());
        when(permissions.findByName("ghost")).thenReturn(Optional.empty());
        CreateLinkService service = new CreateLinkService(links, resolver);

        assertThrows(NotFoundException.class, () -> service.execute("admin",
                new LinkCommand("X", "https://x.com", null, null, true, Set.of("ghost"), Set.of())));
        assertThrows(NotFoundException.class, () -> service.execute("admin",
                new LinkCommand("X", "https://x.com", null, null, true, Set.of(), Set.of("ghost"))));
        verify(links, never()).save(any());
    }

    @Test
    void updateKeepsIdAndCreationDate() {
        LinkDomain current = LinkDomain.create("Old", "https://old.com", null, null, true, Set.of(), Set.of())
                .toBuilder().id(5L).build();
        when(links.findById(5L)).thenReturn(Optional.of(current));

        LinkDomain updated = new UpdateLinkService(links, resolver).execute("admin", 5L, new LinkCommand(
                "New", "https://new.com", "desc", null, false, Set.of(), Set.of("financial")));

        assertEquals(5L, updated.id());
        assertEquals(current.createdAt(), updated.createdAt());
        assertFalse(updated.active());
        assertEquals(Set.of("financial"), updated.permissions());
    }
}
