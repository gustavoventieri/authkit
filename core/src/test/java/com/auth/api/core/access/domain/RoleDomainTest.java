package com.auth.api.core.access.domain;

import com.auth.api.core.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleDomainTest {

    @Test
    void namesAreNormalizedToUpperCase() {
        assertEquals("FINANCE_TEAM", RoleDomain.create("  finance_team ").name());
    }

    @Test
    void invalidNamesAreRejected() {
        assertThrows(BusinessException.class, () -> RoleDomain.create(""));
        assertThrows(BusinessException.class, () -> RoleDomain.create("a"));
        assertThrows(BusinessException.class, () -> RoleDomain.create("1ADMIN"));
        assertThrows(BusinessException.class, () -> RoleDomain.create("with space"));
    }

    @Test
    void systemRolesCannotBeRenamed() {
        assertThrows(BusinessException.class, () -> new RoleDomain(1L, RoleDomain.ADMIN).rename("ROOT"));
        assertThrows(BusinessException.class, () -> new RoleDomain(2L, RoleDomain.USER).rename("MEMBER"));
        assertEquals("EDITORS", new RoleDomain(3L, "EDITOR").rename("editors").name());
    }
}
