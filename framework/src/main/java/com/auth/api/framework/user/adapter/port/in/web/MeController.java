package com.auth.api.framework.user.adapter.port.in.web;

import com.auth.api.core.user.application.port.in.GetCurrentUserUseCase;
import com.auth.api.framework.shared.config.openApi.OpenApiConfiguration;
import com.auth.api.framework.shared.dto.response.ControllerResponseDTO;
import com.auth.api.framework.shared.handler.dto.ErrorResponse;
import com.auth.api.framework.user.adapter.dto.response.CurrentUserResponseDTO;
import com.auth.api.core.auth.application.port.in.password.ChangePasswordUseCase;
import com.auth.api.framework.auth.adapter.dto.ChangePasswordRequestValidator;
import com.auth.api.framework.auth.adapter.port.in.web.support.AuthCookieWriter;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
@Tag(name = "Me Controller")
public class MeController {

    private final GetCurrentUserUseCase getCurrentUserUseCase;
    private final ChangePasswordUseCase changePasswordUseCase;
    private final AuthCookieWriter authCookieWriter;

    public MeController(
            GetCurrentUserUseCase getCurrentUserUseCase,
            ChangePasswordUseCase changePasswordUseCase,
            AuthCookieWriter authCookieWriter
    ) {
        this.getCurrentUserUseCase = getCurrentUserUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
        this.authCookieWriter = authCookieWriter;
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

    @PostMapping("/password")
    @SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Change my password",
            description = "Checks the current password and applies the same policy as sign-up to the new one. "
                    + "Every session of the user is signed out, this one included, so they sign in again."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password changed; session cookies cleared"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Wrong current password, new password equal to it or outside the policy",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Not authenticated",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<ControllerResponseDTO<String>> changePassword(
            @Valid @RequestBody ChangePasswordRequestValidator request,
            Authentication authentication,
            HttpServletResponse response
    ) {
        changePasswordUseCase.execute(authentication.getName(), request.currentPassword(), request.newPassword());
        authCookieWriter.clearAuthCookies(response);

        return ResponseEntity.ok(new ControllerResponseDTO<>("Password changed. Sign in again with the new password.", null));
    }
}
