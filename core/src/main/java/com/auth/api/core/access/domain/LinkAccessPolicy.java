package com.auth.api.core.access.domain;

import java.util.List;
import java.util.function.BiPredicate;

/**
 * Decide se um usuário vê um link do hub, combinando RBAC e ABAC:
 *
 * <ul>
 *     <li><b>Requisitos</b> (todos precisam passar): condições sobre atributos do link ou do usuário.
 *     Hoje: o link estar ativo. Novos atributos (rede, horário, departamento...) entram aqui.</li>
 *     <li><b>Concessões</b> (basta uma): ser ADMIN, ter uma das roles do link ou uma das permissions dele.</li>
 * </ul>
 *
 * Um link sem roles e sem permissions só é concedido ao ADMIN.
 */
public final class LinkAccessPolicy {

    private static final List<BiPredicate<AccessSubject, LinkDomain>> REQUIREMENTS = List.of(
            (subject, link) -> link.active()
    );

    private static final List<BiPredicate<AccessSubject, LinkDomain>> GRANTS = List.of(
            (subject, link) -> subject.isAdmin(),
            (subject, link) -> link.roles().contains(subject.role()),
            (subject, link) -> link.permissions().stream().anyMatch(subject.permissions()::contains)
    );

    private LinkAccessPolicy() {
    }

    public static boolean canAccess(AccessSubject subject, LinkDomain link) {
        return REQUIREMENTS.stream().allMatch(rule -> rule.test(subject, link))
                && GRANTS.stream().anyMatch(rule -> rule.test(subject, link));
    }
}
