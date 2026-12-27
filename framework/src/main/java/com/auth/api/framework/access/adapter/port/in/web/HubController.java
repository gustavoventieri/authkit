package com.auth.api.framework.access.adapter.port.in.web;

import com.auth.api.core.access.application.port.in.hub.GetHubUseCase;
import com.auth.api.framework.access.adapter.dto.response.HubLinkResponseDTO;
import com.auth.api.framework.shared.config.openApi.OpenApiConfiguration;
import com.auth.api.framework.shared.dto.response.ControllerResponseDTO;
import com.auth.api.framework.shared.handler.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/hub")
@Tag(name = "Hub Controller")
public class HubController {

    private final GetHubUseCase getHubUseCase;

    public HubController(GetHubUseCase getHubUseCase) {
        this.getHubUseCase = getHubUseCase;
    }

    @GetMapping
    @SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
    @Operation(
            summary = "Get my hub",
            description = "Active links the authenticated user can access: ADMIN sees all of them, everyone else "
                    + "sees the links of their role or of any of their permissions."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Links of the user, sorted by name"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Not authenticated",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<ControllerResponseDTO<List<HubLinkResponseDTO>>> hub(Authentication authentication) {
        List<HubLinkResponseDTO> links = getHubUseCase.execute(authentication.getName()).stream()
                .map(HubLinkResponseDTO::from)
                .toList();

        return ResponseEntity.ok(new ControllerResponseDTO<>("Hub loaded successfully", links));
    }
}
