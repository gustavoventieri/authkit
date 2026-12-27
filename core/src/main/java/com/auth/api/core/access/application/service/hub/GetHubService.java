package com.auth.api.core.access.application.service.hub;

import com.auth.api.core.access.application.port.in.hub.GetHubUseCase;
import com.auth.api.core.access.application.port.out.LinkPersistencePort;
import com.auth.api.core.access.application.port.out.PermissionPersistencePort;
import com.auth.api.core.access.domain.AccessSubject;
import com.auth.api.core.access.domain.LinkAccessPolicy;
import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.domain.UserDomain;

import java.util.List;
import java.util.stream.Collectors;

public class GetHubService implements GetHubUseCase {

    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;
    private final PermissionPersistencePort permissionPersistencePort;
    private final LinkPersistencePort linkPersistencePort;

    public GetHubService(
            UserAuthenticationPersistencePort userAuthenticationPersistencePort,
            PermissionPersistencePort permissionPersistencePort,
            LinkPersistencePort linkPersistencePort
    ) {
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
        this.permissionPersistencePort = permissionPersistencePort;
        this.linkPersistencePort = linkPersistencePort;
    }

    @Override
    public List<LinkDomain> execute(String userId) {
        UserDomain user = userAuthenticationPersistencePort.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        AccessSubject subject = new AccessSubject(
                user.id(),
                user.role().name(),
                permissionPersistencePort.findByUserId(user.id()).stream()
                        .map(PermissionDomain::name)
                        .collect(Collectors.toSet())
        );

        return linkPersistencePort.findAllActive().stream()
                .filter(link -> LinkAccessPolicy.canAccess(subject, link))
                .toList();
    }
}
