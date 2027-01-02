package com.auth.api.framework.access.adapter.port.out.persistence;

import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.support.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@Import(TestcontainersConfiguration.class)
class LinkRepositoryAdapterTest {

    @Autowired
    LinkPersistencePort links;

    @Autowired
    PermissionPersistencePort permissions;

    @Test
    void savesRolesAndPermissionsAndHidesInactiveLinksFromTheActiveList() {
        PermissionDomain financial = permissions.save(PermissionDomain.create("fin-" + UUID.randomUUID().toString().substring(0, 8)));

        LinkDomain active = links.save(LinkDomain.create("Financial", "https://financial.com", null, null, true,
                Set.of(RoleDomain.USER), Set.of(financial.name())));
        LinkDomain inactive = links.save(LinkDomain.create("Old", "https://old.com", null, null, false, Set.of(), Set.of()));

        LinkDomain reloaded = links.findById(active.id()).orElseThrow();
        assertEquals(Set.of(RoleDomain.USER), reloaded.roles());
        assertEquals(Set.of(financial.name()), reloaded.permissions());

        assertTrue(links.findAllActive().stream().anyMatch(l -> l.id().equals(active.id())));
        assertTrue(links.findAllActive().stream().noneMatch(l -> l.id().equals(inactive.id())));
        assertTrue(links.findAll().stream().anyMatch(l -> l.id().equals(inactive.id())));
    }

    @Test
    void deletingAPermissionRemovesItFromLinks() {
        PermissionDomain temp = permissions.save(PermissionDomain.create("tmp-" + UUID.randomUUID().toString().substring(0, 8)));
        LinkDomain link = links.save(LinkDomain.create("Temp", "https://temp.com", null, null, true, Set.of(), Set.of(temp.name())));

        permissions.deleteById(temp.id());

        assertTrue(links.findById(link.id()).orElseThrow().permissions().isEmpty());
    }
}
