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
import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.framework.auth.adapter.port.in.web.support.ClientIpResolver;
import com.auth.api.framework.auth.adapter.port.in.web.support.ClientRequestInfo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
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
    private final ClientIpResolver clientIpResolver;

    public MeController(
            GetCurrentUserUseCase getCurrentUserUseCase,
            ChangePasswordUseCase changePasswordUseCase,
            AuthCookieWriter authCookieWriter,
            ClientIpResolver clientIpResolver
    ) {
        this.getCurrentUserUseCase = getCurrentUserUseCase;
        this.changePasswordUseCase = changePasswordUseCase;
        this.authCookieWriter = authCookieWriter;
        this.clientIpResolver = clientIpResolver;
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
            description = "Checks the current password and applies the password policy to the new one. "
                    + "Every session of the user is signed out. If the current password was temporary (set by an admin), "
                    + "a new session without the password-change restriction is returned in the cookies; "
                    + "otherwise the cookies are cleared and the user signs in again."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password changed; new session cookies or cleared cookies"),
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
            HttpServletRequest httpRequest,
            HttpServletResponse response
    ) {
        String currentSessionId = authentication.getDetails() instanceof String sid ? sid : null;
        Optional<AuthResponse> newSession = changePasswordUseCase.execute(
                authentication.getName(),
                request.currentPassword(),
                request.newPassword(),
                currentSessionId,
                clientIpResolver.ip(httpRequest),
                ClientRequestInfo.device(httpRequest)
        );

        if (newSession.isPresent()) {
            authCookieWriter.addAuthCookies(response, newSession.get());
            return ResponseEntity.ok(new ControllerResponseDTO<>("Password changed. You're all set.", null));
        }
        authCookieWriter.clearAuthCookies(response);
        return ResponseEntity.ok(new ControllerResponseDTO<>("Password changed. Sign in again with the new password.", null));
    }
}
