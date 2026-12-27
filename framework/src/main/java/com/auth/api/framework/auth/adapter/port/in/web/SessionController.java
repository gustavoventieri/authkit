package com.auth.api.framework.auth.adapter.port.in.web;

import com.auth.api.core.auth.application.dto.response.AuthResponse;
import com.auth.api.core.auth.application.port.in.refreshToken.ListSessionsUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.RenewRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.refreshToken.RevokeRefreshTokenUseCase;
import com.auth.api.core.auth.application.port.in.sign.SignOutUseCase;
import com.auth.api.framework.auth.adapter.dto.response.SessionResponseDTO;
import com.auth.api.framework.auth.adapter.port.in.web.support.AuthCookieWriter;
import com.auth.api.framework.shared.dto.response.ControllerResponseDTO;
import com.auth.api.framework.shared.handler.dto.ErrorResponse;
import com.auth.api.core.shared.exception.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.auth.api.framework.shared.config.openApi.OpenApiConfiguration;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sessions")
@Tag(name = "Session Controller")
public class SessionController {

    private final RenewRefreshTokenUseCase renewRefreshTokenUseCase;
    private final RevokeRefreshTokenUseCase revokeRefreshTokenUseCase;
    private final SignOutUseCase signOutUseCase;
    private final AuthCookieWriter authCookieWriter;
    private final ListSessionsUseCase listSessionsUseCase;

    public SessionController(
            RenewRefreshTokenUseCase renewRefreshTokenUseCase,
            RevokeRefreshTokenUseCase revokeRefreshTokenUseCase,
            SignOutUseCase signOutUseCase,
            AuthCookieWriter authCookieWriter,
            ListSessionsUseCase listSessionsUseCase
    ) {
        this.renewRefreshTokenUseCase = renewRefreshTokenUseCase;
        this.revokeRefreshTokenUseCase = revokeRefreshTokenUseCase;
        this.signOutUseCase = signOutUseCase;
        this.authCookieWriter = authCookieWriter;
        this.listSessionsUseCase = listSessionsUseCase;
    }

    @GetMapping
    @SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
    @Operation(
            summary = "List sessions",
            description = "List the active sessions (devices) of the authenticated user. "
                    + "The session making the request is flagged as current."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Active sessions, newest first"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Not authenticated",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public ResponseEntity<ControllerResponseDTO<List<SessionResponseDTO>>> listSessions(
            Authentication authentication
    ) {
        // O SecurityFilter guarda o sid do access token nos details
        String currentSessionId = authentication.getDetails() instanceof String sid ? sid : null;

        List<SessionResponseDTO> sessions = listSessionsUseCase
                .execute(authentication.getName(), currentSessionId)
                .stream()
                .map(SessionResponseDTO::from)
                .toList();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ControllerResponseDTO<>(
                        "Sessions listed successfully",
                        sessions
                ));
    }

    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh access token",
            description = "Generate a new access token using the current refresh token."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Access token refreshed successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid or expired refresh token",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public ResponseEntity<ControllerResponseDTO<String>> refreshToken(
            HttpServletRequest request,
            HttpServletResponse response
    ) {

        String refreshToken = getRefreshToken(request);

        try {

            AuthResponse authResponse =
                    renewRefreshTokenUseCase.execute(refreshToken);

            authCookieWriter.addAuthCookies(response, authResponse);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(new ControllerResponseDTO<>(
                            "Token refreshed successfully",
                            null
                    ));

        } catch (BusinessException ex) {

            authCookieWriter.clearAuthCookies(response);

            throw ex;
        }
    }

    @PostMapping("/logout")
    @Operation(
            summary = "Logout",
            description = "Revoke the current session and clear authentication cookies."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Logged out successfully"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid refresh token",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public ResponseEntity<ControllerResponseDTO<String>> logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {

        String refreshToken = getRefreshToken(request);

        try {

            signOutUseCase.execute(refreshToken);

        } finally {

            authCookieWriter.clearAuthCookies(response);
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ControllerResponseDTO<>(
                        "Logout successful",
                        null
                ));
    }

    @DeleteMapping("/revoke/{sessionId}")
    @SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
    @SecurityRequirement(name = OpenApiConfiguration.CSRF_HEADER)
    @Operation(
            summary = "Revoke session",
            description = "Revoke a specific session belonging to the authenticated user."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Session revoked successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Session not found",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public ResponseEntity<ControllerResponseDTO<String>> revokeSession(
            @PathVariable String sessionId,
            Authentication authentication
    ) {

        String userId = authentication.getName();

        revokeRefreshTokenUseCase.execute(
                sessionId,
                userId
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ControllerResponseDTO<>(
                        "Session revoked successfully",
                        null
                ));
    }

    private String getRefreshToken(
            HttpServletRequest request
    ) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            throw new BusinessException(
                    "Refresh token not found"
            );
        }

        for (Cookie cookie : cookies) {

            if (AuthCookieWriter.REFRESH_TOKEN_NAME.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        throw new BusinessException(
                "Refresh token not found"
        );
    }
}
