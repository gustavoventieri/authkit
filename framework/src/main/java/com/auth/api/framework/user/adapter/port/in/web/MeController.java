package com.auth.api.framework.user.adapter.port.in.web;

import com.auth.api.core.user.application.port.in.GetCurrentUserUseCase;
import com.auth.api.framework.shared.config.openApi.OpenApiConfiguration;
import com.auth.api.framework.shared.dto.response.ControllerResponseDTO;
import com.auth.api.framework.shared.handler.dto.ErrorResponse;
import com.auth.api.framework.user.adapter.dto.response.CurrentUserResponseDTO;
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

@RestController
@RequestMapping("/me")
@Tag(name = "Me Controller")
public class MeController {

    private final GetCurrentUserUseCase getCurrentUserUseCase;

    public MeController(GetCurrentUserUseCase getCurrentUserUseCase) {
        this.getCurrentUserUseCase = getCurrentUserUseCase;
    }

    @GetMapping
    @SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
    @Operation(
            summary = "Get the authenticated user",
            description = "Role and permissions are read from the database, so they reflect an admin's changes immediately."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authenticated user"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Not authenticated",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<ControllerResponseDTO<CurrentUserResponseDTO>> me(Authentication authentication) {
        CurrentUserResponseDTO body = CurrentUserResponseDTO.from(getCurrentUserUseCase.execute(authentication.getName()));

        return ResponseEntity.ok(new ControllerResponseDTO<>("Authenticated user", body));
    }
}
