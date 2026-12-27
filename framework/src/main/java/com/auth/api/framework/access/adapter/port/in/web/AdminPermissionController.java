package com.auth.api.framework.access.adapter.port.in.web;

import com.auth.api.core.access.application.port.in.permission.*;
import com.auth.api.core.access.domain.PermissionDomain;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.access.adapter.dto.PermissionRequestValidator;
import com.auth.api.framework.access.adapter.dto.response.PermissionResponseDTO;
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
@RequestMapping("/admin/permissions")
@Tag(name = "Admin Permission Controller")
@SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
public class AdminPermissionController {

    private final ListPermissionsUseCase listPermissionsUseCase;
    private final CreatePermissionUseCase createPermissionUseCase;
    private final UpdatePermissionUseCase updatePermissionUseCase;
    private final DeletePermissionUseCase deletePermissionUseCase;

    public AdminPermissionController(
            ListPermissionsUseCase listPermissionsUseCase,
            CreatePermissionUseCase createPermissionUseCase,
            UpdatePermissionUseCase updatePermissionUseCase,
            DeletePermissionUseCase deletePermissionUseCase
    ) {
        this.listPermissionsUseCase = listPermissionsUseCase;
        this.createPermissionUseCase = createPermissionUseCase;
        this.updatePermissionUseCase = updatePermissionUseCase;
        this.deletePermissionUseCase = deletePermissionUseCase;
    }

    @GetMapping
    @RequiredRole(RoleDomain.ADMIN)
    @Operation(summary = "List permissions (admin)")
    public ResponseEntity<ControllerResponseDTO<List<PermissionResponseDTO>>> list() {
        List<PermissionResponseDTO> permissions = listPermissionsUseCase.execute().stream()
                .map(PermissionResponseDTO::from)
                .toList();

        return ResponseEntity.ok(new ControllerResponseDTO<>("Permissions listed successfully", permissions));
    }

    @PostMapping
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(summary = "Create permission (admin)", description = "The name is stored in lower case.")
    public ResponseEntity<ControllerResponseDTO<PermissionResponseDTO>> create(
            @Valid @RequestBody PermissionRequestValidator request,
            Authentication authentication
    ) {
        PermissionDomain permission = createPermissionUseCase.execute(authentication.getName(), request.name());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ControllerResponseDTO<>("Permission created successfully", PermissionResponseDTO.from(permission)));
    }

    @PutMapping("/{permissionId}")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Rename permission (admin)",
            description = "The name goes in the access token: sites checking the old name stop recognizing it "
                    + "once tokens are refreshed."
    )
    public ResponseEntity<ControllerResponseDTO<PermissionResponseDTO>> update(
            @PathVariable Long permissionId,
            @Valid @RequestBody PermissionRequestValidator request,
            Authentication authentication
    ) {
        PermissionDomain permission =
                updatePermissionUseCase.execute(authentication.getName(), permissionId, request.name());

        return ResponseEntity.ok(new ControllerResponseDTO<>("Permission updated successfully", PermissionResponseDTO.from(permission)));
    }

    @DeleteMapping("/{permissionId}")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Delete permission (admin)",
            description = "Also removes it from every user and link."
    )
    public ResponseEntity<ControllerResponseDTO<String>> delete(
            @PathVariable Long permissionId,
            Authentication authentication
    ) {
        deletePermissionUseCase.execute(authentication.getName(), permissionId);

        return ResponseEntity.ok(new ControllerResponseDTO<>("Permission deleted successfully", null));
    }
}
