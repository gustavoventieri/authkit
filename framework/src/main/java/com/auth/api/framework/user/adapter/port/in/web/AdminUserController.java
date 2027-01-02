package com.auth.api.framework.user.adapter.port.in.web;

import com.auth.api.core.access.domain.RoleDomain;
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

    public AdminUserController(ListUsersUseCase listUsersUseCase) {
        this.listUsersUseCase = listUsersUseCase;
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
