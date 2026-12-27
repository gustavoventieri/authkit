package com.auth.api.framework.access.adapter.port.in.web;

import com.auth.api.core.access.application.port.in.permission.GrantUserPermissionUseCase;
import com.auth.api.core.access.application.port.in.permission.ListUserPermissionsUseCase;
import com.auth.api.core.access.application.port.in.permission.RevokeUserPermissionUseCase;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.access.adapter.dto.GrantPermissionRequestValidator;
import com.auth.api.framework.access.adapter.dto.response.PermissionResponseDTO;
import com.auth.api.framework.shared.config.openApi.OpenApiConfiguration;
import com.auth.api.framework.shared.config.security.annotations.RequiredRole;
import com.auth.api.framework.shared.dto.response.ControllerResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/users/{userId}/permissions")
@Tag(name = "Admin User Permission Controller")
@SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
public class AdminUserPermissionController {

    private final ListUserPermissionsUseCase listUserPermissionsUseCase;
    private final GrantUserPermissionUseCase grantUserPermissionUseCase;
    private final RevokeUserPermissionUseCase revokeUserPermissionUseCase;

    public AdminUserPermissionController(
            ListUserPermissionsUseCase listUserPermissionsUseCase,
            GrantUserPermissionUseCase grantUserPermissionUseCase,
            RevokeUserPermissionUseCase revokeUserPermissionUseCase
    ) {
        this.listUserPermissionsUseCase = listUserPermissionsUseCase;
        this.grantUserPermissionUseCase = grantUserPermissionUseCase;
        this.revokeUserPermissionUseCase = revokeUserPermissionUseCase;
    }

    @GetMapping
    @RequiredRole(RoleDomain.ADMIN)
    @Operation(summary = "List a user's permissions (admin)")
    public ResponseEntity<ControllerResponseDTO<List<PermissionResponseDTO>>> list(@PathVariable String userId) {
        List<PermissionResponseDTO> permissions = listUserPermissionsUseCase.execute(userId).stream()
                .map(PermissionResponseDTO::from)
                .toList();

        return ResponseEntity.ok(new ControllerResponseDTO<>("User permissions listed successfully", permissions));
    }

    @PostMapping
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Grant a permission to a user (admin)",
            description = "Takes effect in the hub immediately and in the access token on its next refresh."
    )
    public ResponseEntity<ControllerResponseDTO<String>> grant(
            @PathVariable String userId,
            @Valid @RequestBody GrantPermissionRequestValidator request,
            Authentication authentication
    ) {
        grantUserPermissionUseCase.execute(authentication.getName(), userId, request.permission());

        return ResponseEntity.ok(new ControllerResponseDTO<>("Permission granted successfully", null));
    }

    @DeleteMapping("/{permission}")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Revoke a permission from a user (admin)",
            description = "Takes effect in the hub immediately and in the access token on its next refresh."
    )
    public ResponseEntity<ControllerResponseDTO<String>> revoke(
            @PathVariable String userId,
            @PathVariable String permission,
            Authentication authentication
    ) {
        revokeUserPermissionUseCase.execute(authentication.getName(), userId, permission);

        return ResponseEntity.ok(new ControllerResponseDTO<>("Permission revoked successfully", null));
    }
}
