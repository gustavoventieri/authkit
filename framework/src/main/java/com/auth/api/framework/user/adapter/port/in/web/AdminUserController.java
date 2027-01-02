package com.auth.api.framework.user.adapter.port.in.web;

import com.auth.api.core.access.domain.RoleDomain;
import com.auth.api.core.auth.application.port.in.password.AdminResetPasswordUseCase;
import com.auth.api.core.user.application.port.in.CreateUserByAdminUseCase;
import com.auth.api.framework.shared.handler.dto.ErrorResponse;
import com.auth.api.framework.user.adapter.dto.CreateUserRequestValidator;
import com.auth.api.framework.user.adapter.dto.response.CreatedUserResponseDTO;
import com.auth.api.framework.user.adapter.dto.response.TemporaryPasswordResponseDTO;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.auth.api.core.shared.exception.BusinessException;
import com.auth.api.core.user.application.dto.UserPage;
import com.auth.api.core.user.application.port.in.ListUsersUseCase;
import com.auth.api.framework.shared.config.openApi.OpenApiConfiguration;
import com.auth.api.framework.shared.config.security.annotations.RequiredRole;
import com.auth.api.framework.shared.dto.response.ControllerResponseDTO;
import com.auth.api.framework.shared.dto.response.PageResponseDTO;
import com.auth.api.framework.shared.validation.EmojiRanges;
import com.auth.api.framework.user.adapter.dto.response.AdminUserResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/users")
@Tag(name = "Admin User Controller")
@SecurityRequirement(name = OpenApiConfiguration.ACCESS_TOKEN_COOKIE)
public class AdminUserController {

    private static final int MAX_SEARCH_LENGTH = 255;

    private final ListUsersUseCase listUsersUseCase;
    private final CreateUserByAdminUseCase createUserByAdminUseCase;
    private final AdminResetPasswordUseCase adminResetPasswordUseCase;

    public AdminUserController(
            ListUsersUseCase listUsersUseCase,
            CreateUserByAdminUseCase createUserByAdminUseCase,
            AdminResetPasswordUseCase adminResetPasswordUseCase
    ) {
        this.listUsersUseCase = listUsersUseCase;
        this.createUserByAdminUseCase = createUserByAdminUseCase;
        this.adminResetPasswordUseCase = adminResetPasswordUseCase;
    }

    @PostMapping
    @RequiredRole(RoleDomain.ADMIN)
    @Operation(
            summary = "Create a user (admin)",
            description = "Replaces the public sign up. The account is verified and gets a random temporary password, "
                    + "returned only in this response. On the first sign in the user sets up MFA and then must change it."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid data, email already registered or role not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<ControllerResponseDTO<CreatedUserResponseDTO>> create(
            @Valid @RequestBody CreateUserRequestValidator request,
            Authentication authentication
    ) {
        CreatedUserResponseDTO body = CreatedUserResponseDTO.from(
                createUserByAdminUseCase.execute(authentication.getName(), request.name(), request.email(), request.role())
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(new ControllerResponseDTO<>("User created. Share the temporary password with them", body));
    }

    @PostMapping("/{userId}/password/reset")
    @RequiredRole(RoleDomain.ADMIN)
    @Operation(
            summary = "Reset a user's password (admin)",
            description = "Sets a random temporary password, signs the user out everywhere and requires a password "
                    + "change on the next sign in. MFA is kept. Admins can't reset their own password."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password reset"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Tried to reset your own password",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    public ResponseEntity<ControllerResponseDTO<TemporaryPasswordResponseDTO>> resetPassword(
            @PathVariable String userId,
            Authentication authentication
    ) {
        String temporaryPassword = adminResetPasswordUseCase.execute(authentication.getName(), userId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new ControllerResponseDTO<>(
                        "Password reset. Share the temporary password with them",
                        new TemporaryPasswordResponseDTO(temporaryPassword)
                ));
    }

    @GetMapping
    @RequiredRole(RoleDomain.ADMIN)
    @Operation(
            summary = "List users (admin)",
            description = "Newest first. The id of each user is what the other /admin/users/{userId} endpoints take."
    )
    public ResponseEntity<ControllerResponseDTO<PageResponseDTO<AdminUserResponseDTO>>> list(
            @Parameter(description = "Part of the name or email, case insensitive")
            @RequestParam(required = false) String search,
            @Parameter(description = "Page number, starting at 0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Users per page, from 1 to " + ListUsersUseCase.MAX_PAGE_SIZE)
            @RequestParam(defaultValue = "20") int size
    ) {
        if (search != null && search.length() > MAX_SEARCH_LENGTH) {
            throw new BusinessException("Search must not exceed " + MAX_SEARCH_LENGTH + " characters");
        }
        if (EmojiRanges.containsEmoji(search)) {
            throw new BusinessException("Emoji are not allowed");
        }

        UserPage result = listUsersUseCase.execute(search, page, size);
        PageResponseDTO<AdminUserResponseDTO> body = new PageResponseDTO<>(
                result.users().stream().map(AdminUserResponseDTO::from).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()
        );

        return ResponseEntity.ok(new ControllerResponseDTO<>("Users listed successfully", body));
    }
}
