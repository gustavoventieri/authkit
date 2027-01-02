package com.auth.api.core.access.application.service.hub;

import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.auth.api.core.support.TestFixtures.USER_ID;
import static com.auth.api.core.support.TestFixtures.activeUser;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetHubServiceTest {

    private final UserAuthenticationPersistencePort users = mock(UserAuthenticationPersistencePort.class);
    private final PermissionPersistencePort permissions = mock(PermissionPersistencePort.class);
    private final LinkPersistencePort links = mock(LinkPersistencePort.class);
    private final GetHubService service = new GetHubService(users, permissions, links);

    @Test
    void usesTheCurrentPermissionsFromTheDatabase() {
        when(users.findById(USER_ID)).thenReturn(Optional.of(activeUser()));
        when(permissions.findByUserId(USER_ID)).thenReturn(List.of(new PermissionDomain(1L, "financial")));
        when(links.findAllActive()).thenReturn(List.of(
                LinkDomain.create("arts.com", "https://arts.com", null, null, true, Set.of(), Set.of("arts")),
                LinkDomain.create("financial.com", "https://financial.com", null, null, true, Set.of(), Set.of("financial"))
        ));

        assertEquals(List.of("financial.com"), service.execute(USER_ID).stream().map(LinkDomain::name).toList());
    }

    @Test
    void unknownUserIsNotFound() {
        when(users.findById("ghost")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.execute("ghost"));
    }
}
