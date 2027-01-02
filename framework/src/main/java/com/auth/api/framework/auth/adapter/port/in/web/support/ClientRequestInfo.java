package com.auth.api.framework.auth.adapter.port.in.web.support;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientRequestInfo {

    private ClientRequestInfo() {
    }

    static final String UNKNOWN_DEVICE = "Unknown device";

    /** Tamanho da coluna tb_refresh_tokens.device. */
    static final int MAX_DEVICE_LENGTH = 255;

    /**
     * User-Agent do cliente; sem ele (scripts, alguns clientes HTTP), "Unknown device" em vez de nulo.
     * Cortado no tamanho da coluna: um User-Agent enorme não pode impedir o login.
     */
    public static String device(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null || userAgent.isBlank()) return UNKNOWN_DEVICE;
        return userAgent.length() > MAX_DEVICE_LENGTH ? userAgent.substring(0, MAX_DEVICE_LENGTH) : userAgent;
    }
}
