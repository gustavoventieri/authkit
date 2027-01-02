package com.auth.api.core.access.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** O cenário pedido: financial.com e arts.com por permission, portal.com para todos os USER. */
class LinkAccessPolicyTest {

    private static final LinkDomain FINANCIAL = link("financial.com", true, Set.of(), Set.of("financial"));
    private static final LinkDomain ARTS = link("arts.com", true, Set.of(), Set.of("arts"));
    private static final LinkDomain PORTAL = link("portal.com", true, Set.of(RoleDomain.USER), Set.of());
    private static final LinkDomain ADMIN_ONLY = link("admin.com", true, Set.of(), Set.of());
    private static final LinkDomain DISABLED = link("old.com", false, Set.of(RoleDomain.USER), Set.of("arts"));

    private static final List<LinkDomain> ALL = List.of(FINANCIAL, ARTS, PORTAL, ADMIN_ONLY, DISABLED);

    @Test
    void adminSeesEveryActiveLink() {
        assertEquals(List.of("financial.com", "arts.com", "portal.com", "admin.com"),
                visible(new AccessSubject("a", RoleDomain.ADMIN, Set.of())));
    }

    @Test
    void userSeesTheLinksOfEachPermissionPlusTheLinksOfTheRole() {
        assertEquals(List.of("arts.com", "portal.com"), visible(user(Set.of("arts"))));
        assertEquals(List.of("financial.com", "portal.com"), visible(user(Set.of("financial"))));
        assertEquals(List.of("financial.com", "arts.com", "portal.com"), visible(user(Set.of("arts", "financial"))));
        assertEquals(List.of("portal.com"), visible(user(Set.of())));
    }

    @Test
    void customRoleOnlySeesLinksOfThatRoleOrPermissions() {
        LinkDomain editors = link("editors.com", true, Set.of("EDITOR"), Set.of());
        AccessSubject editor = new AccessSubject("e", "EDITOR", Set.of());

        assertTrue(LinkAccessPolicy.canAccess(editor, editors));
        assertFalse(LinkAccessPolicy.canAccess(editor, PORTAL), "USER links are not for other roles");
    }

    @Test
    void inactiveLinksAreHiddenEvenFromAdmins() {
        assertFalse(LinkAccessPolicy.canAccess(new AccessSubject("a", RoleDomain.ADMIN, Set.of()), DISABLED));
        assertFalse(LinkAccessPolicy.canAccess(user(Set.of("arts")), DISABLED));
    }

    private static List<String> visible(AccessSubject subject) {
        return ALL.stream().filter(link -> LinkAccessPolicy.canAccess(subject, link)).map(LinkDomain::name).toList();
    }

    private static AccessSubject user(Set<String> permissions) {
        return new AccessSubject("u", RoleDomain.USER, permissions);
    }

    private static LinkDomain link(String name, boolean active, Set<String> roles, Set<String> permissions) {
        return LinkDomain.create(name, "https://" + name, null, null, active, roles, permissions);
    }
}
