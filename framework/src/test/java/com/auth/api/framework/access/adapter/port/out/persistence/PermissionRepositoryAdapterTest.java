package com.auth.api.framework.access.adapter.port.out.persistence;

import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.framework.support.TestUsers;
import com.auth.api.framework.support.TestcontainersConfiguration;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@Import(TestcontainersConfiguration.class)
class PermissionRepositoryAdapterTest {

    @Autowired
    PermissionPersistencePort permissions;

    @Autowired
    SpringUserDataRepository users;

    @Autowired
    SpringRoleDataRepository roles;

    @Test
    void grantIsIdempotentAndRevokeRemovesOnlyThatPermission() {
        String userId = TestUsers.create(users, roles);
        PermissionDomain arts = permissions.save(PermissionDomain.create(unique("arts")));
        PermissionDomain financial = permissions.save(PermissionDomain.create(unique("financial")));

        permissions.grantToUser(userId, arts.id());
        permissions.grantToUser(userId, arts.id());
        permissions.grantToUser(userId, financial.id());
        assertEquals(List.of(arts.name(), financial.name()), names(userId));

        permissions.revokeFromUser(userId, arts.id());
        assertEquals(List.of(financial.name()), names(userId));
    }

    @Test
    void deletingAPermissionRemovesItFromEveryUser() {
        String userId = TestUsers.create(users, roles);
        PermissionDomain temp = permissions.save(PermissionDomain.create(unique("temp")));
        permissions.grantToUser(userId, temp.id());

        permissions.deleteById(temp.id());

        assertTrue(names(userId).isEmpty());
    }

    private List<String> names(String userId) {
        return permissions.findByUserId(userId).stream().map(PermissionDomain::name).toList();
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
