package com.auth.api.framework.auth.adapter.port.in.web.support;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientRequestInfo {

    private ClientRequestInfo() {
    }

    public static String device(HttpServletRequest request) {
        return request.getHeader("User-Agent");
    }
}
