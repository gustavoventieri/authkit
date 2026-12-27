package com.auth.api.framework.access.adapter.port.in.web;

import com.auth.api.core.access.application.port.in.link.CreateLinkUseCase;
import com.auth.api.core.access.application.port.in.link.DeleteLinkUseCase;
import com.auth.api.core.access.application.port.in.link.ListLinksUseCase;
import com.auth.api.core.access.application.port.in.link.UpdateLinkUseCase;
import com.auth.api.core.access.domain.LinkDomain;
import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.framework.access.adapter.dto.LinkRequestValidator;
import com.auth.api.framework.access.adapter.dto.response.LinkResponseDTO;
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
@RequestMapping("/admin/links")
@Tag(name = "Admin Link Controller")
@SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
public class AdminLinkController {

    private final ListLinksUseCase listLinksUseCase;
    private final CreateLinkUseCase createLinkUseCase;
    private final UpdateLinkUseCase updateLinkUseCase;
    private final DeleteLinkUseCase deleteLinkUseCase;

    public AdminLinkController(
            ListLinksUseCase listLinksUseCase,
            CreateLinkUseCase createLinkUseCase,
            UpdateLinkUseCase updateLinkUseCase,
            DeleteLinkUseCase deleteLinkUseCase
    ) {
        this.listLinksUseCase = listLinksUseCase;
        this.createLinkUseCase = createLinkUseCase;
        this.updateLinkUseCase = updateLinkUseCase;
        this.deleteLinkUseCase = deleteLinkUseCase;
    }

    @GetMapping
    @RequiredRole(RoleDomain.ADMIN)
    @Operation(summary = "List links (admin)", description = "Every link, including inactive ones, with who can see it.")
    public ResponseEntity<ControllerResponseDTO<List<LinkResponseDTO>>> list() {
        List<LinkResponseDTO> links = listLinksUseCase.execute().stream()
                .map(LinkResponseDTO::from)
                .toList();

        return ResponseEntity.ok(new ControllerResponseDTO<>("Links listed successfully", links));
    }

    @PostMapping
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Create link (admin)",
            description = "A user sees the link if they have one of its roles OR one of its permissions; "
                    + "ADMIN sees every link. Only absolute http/https URLs are accepted."
    )
    public ResponseEntity<ControllerResponseDTO<LinkResponseDTO>> create(
            @Valid @RequestBody LinkRequestValidator request,
            Authentication authentication
    ) {
        LinkDomain link = createLinkUseCase.execute(authentication.getName(), request.toCommand());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ControllerResponseDTO<>("Link created successfully", LinkResponseDTO.from(link)));
    }

    @PutMapping("/{linkId}")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(summary = "Update link (admin)", description = "Replaces every field, including roles and permissions.")
    public ResponseEntity<ControllerResponseDTO<LinkResponseDTO>> update(
            @PathVariable Long linkId,
            @Valid @RequestBody LinkRequestValidator request,
            Authentication authentication
    ) {
        LinkDomain link = updateLinkUseCase.execute(authentication.getName(), linkId, request.toCommand());

        return ResponseEntity.ok(new ControllerResponseDTO<>("Link updated successfully", LinkResponseDTO.from(link)));
    }

    @DeleteMapping("/{linkId}")
    @RequiredRole(RoleDomain.ADMIN)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(summary = "Delete link (admin)")
    public ResponseEntity<ControllerResponseDTO<String>> delete(
            @PathVariable Long linkId,
            Authentication authentication
    ) {
        deleteLinkUseCase.execute(authentication.getName(), linkId);

        return ResponseEntity.ok(new ControllerResponseDTO<>("Link deleted successfully", null));
    }
}
