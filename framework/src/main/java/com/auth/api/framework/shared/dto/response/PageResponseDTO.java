package com.auth.api.framework.shared.dto.response;

import java.util.List;

/** Página de uma listagem: page começa em 0. */
public record PageResponseDTO<T>(List<T> items, int page, int size, long totalElements, int totalPages) {
}
