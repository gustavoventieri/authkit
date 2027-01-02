package com.auth.api.core.user.application.dto;

import com.auth.api.core.user.domain.UserDomain;

import java.util.List;

/** Uma página da listagem de usuários (page começa em 0). */
public record UserPage(List<UserDomain> users, int page, int size, long totalElements, int totalPages) {
}
