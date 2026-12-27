package com.auth.api.framework.access.adapter.port.in.web;

import com.auth.api.core.access.application.port.in.role.*;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.access.adapter.dto.AssignRoleRequestValidator;
import com.auth.api.framework.access.adapter.dto.RoleRequestValidator;
import com.auth.api.framework.access.adapter.dto.response.RoleResponseDTO;
import com.auth.api.framework.shared.config.openApi.OpenApiConfiguration;
import com.auth.api.framework.shared.config.security.annotations.RequiredRole;
import com.auth.api.framework.shared.dto.response.ControllerResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin Role Controller")
@SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
public class AdminRoleController {

    private final ListRolesUseCase listRolesUseCase;
    private final CreateRoleUseCase createRoleUseCase;
    private final UpdateRoleUseCase updateRoleUseCase;
    private final DeleteRoleUseCase deleteRoleUseCase;
    private final AssignUserRoleUseCase assignUserRoleUseCase;

    public AdminRoleController(
            ListRolesUseCase listRolesUseCase,
            CreateRoleUseCase createRoleUseCase,
            UpdateRoleUseCase updateRoleUseCase,
            DeleteRoleUseCase deleteRoleUseCase,
            AssignUserRoleUseCase assignUserRoleUseCase
    ) {
        this.listRolesUseCase = listRolesUseCase;
        this.createRoleUseCase = createRoleUseCase;
        this.updateRoleUseCase = updateRoleUseCase;
        this.deleteRoleUseCase = deleteRoleUseCase;
        this.assignUserRoleUseCase = assignUserRoleUseCase;
    }

    @GetMapping("/roles")
    @RequiredRole(RoleDomain.ADMIN)
    @Operation(summary = "List roles (admin)")
    public ResponseEntity<ControllerResponseDTO<List<RoleResponseDTO>>> list() {
        List<RoleResponseDTO> roles = listRolesUseCase.execute().stream()
                .map(RoleResponseDTO::from)
                .toList();

        return ResponseEntity.ok(new ControllerResponseDTO<>("Roles listed successfully", roles));
    }

    @PostMapping("/roles")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(summary = "Create role (admin)", description = "The name is stored in upper case.")
    public ResponseEntity<ControllerResponseDTO<RoleResponseDTO>> create(
            @Valid @RequestBody RoleRequestValidator request,
            Authentication authentication
    ) {
        RoleDomain role = createRoleUseCase.execute(authentication.getName(), request.name());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ControllerResponseDTO<>("Role created successfully", RoleResponseDTO.from(role)));
    }

    @PutMapping("/roles/{roleId}")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(summary = "Rename role (admin)", description = "System roles (ADMIN, USER) cannot be renamed.")
    public ResponseEntity<ControllerResponseDTO<RoleResponseDTO>> update(
            @PathVariable Long roleId,
            @Valid @RequestBody RoleRequestValidator request,
            Authentication authentication
    ) {
        RoleDomain role = updateRoleUseCase.execute(authentication.getName(), roleId, request.name());

        return ResponseEntity.ok(new ControllerResponseDTO<>("Role updated successfully", RoleResponseDTO.from(role)));
    }

    @DeleteMapping("/roles/{roleId}")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Delete role (admin)",
            description = "System roles cannot be deleted, nor roles still assigned to users."
    )
    public ResponseEntity<ControllerResponseDTO<String>> delete(
            @PathVariable Long roleId,
            Authentication authentication
    ) {
        deleteRoleUseCase.execute(authentication.getName(), roleId);

        return ResponseEntity.ok(new ControllerResponseDTO<>("Role deleted successfully", null));
    }

    @PutMapping("/users/{userId}/role")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Change a user's role (admin)",
            description = "Takes effect in the hub immediately and in the access token on its next refresh. "
                    + "Admins cannot change their own role."
    )
    public ResponseEntity<ControllerResponseDTO<String>> assignRole(
            @PathVariable String userId,
            @Valid @RequestBody AssignRoleRequestValidator request,
            Authentication authentication
    ) {
        assignUserRoleUseCase.execute(authentication.getName(), userId, request.role());

        return ResponseEntity.ok(new ControllerResponseDTO<>("User role updated successfully", null));
    }
}
