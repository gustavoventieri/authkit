package com.auth.api.core.access.application.service.role;

import com.auth.api.core.access.application.port.in.role.AssignUserRoleUseCase;
import com.auth.api.core.access.application.port.out.RolePersistencePort;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.shared.exception.NotFoundException;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.domain.UserDomain;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AssignUserRoleService implements AssignUserRoleUseCase {

    private final RolePersistencePort rolePersistencePort;
    private final UserAuthenticationPersistencePort userAuthenticationPersistencePort;

    public AssignUserRoleService(
            RolePersistencePort rolePersistencePort,
            UserAuthenticationPersistencePort userAuthenticationPersistencePort
    ) {
        this.rolePersistencePort = rolePersistencePort;
        this.userAuthenticationPersistencePort = userAuthenticationPersistencePort;
    }

    @Override
    public void execute(String adminUserId, String userId, String roleName) {
        // Como no reset de MFA: uma sessão de admin comprometida não altera a própria role,
        // e assim sempre sobra ao menos um admin
        if (adminUserId.equals(userId)) {
            throw new BusinessException("Admins cannot change their own role. Ask another admin");
        }

        RoleDomain role = rolePersistencePort.findByName(RoleDomain.normalize(roleName))
                .orElseThrow(() -> new NotFoundException("Role not found"));
        UserDomain user = userAuthenticationPersistencePort.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        userAuthenticationPersistencePort.save(user.changeRole(role));
        log.warn("AUDIT user_role_changed admin={} user={} from={} to={}",
                adminUserId, userId, user.role().name(), role.name());
    }
}
