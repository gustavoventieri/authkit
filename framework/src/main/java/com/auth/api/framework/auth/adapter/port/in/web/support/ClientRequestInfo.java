package com.auth.api.framework.auth.adapter.port.in.web.support;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientRequestInfo {

    private ClientRequestInfo() {
    }

    public static String device(HttpServletRequest request) {
        return request.getHeader("User-Agent");
    }

    /**
     * Não lê o X-Forwarded-For direto: qualquer cliente pode enviá-lo. Com
     * server.forward-headers-strategy=native o Tomcat só aplica o header quando a requisição vem de
     * um proxy confiável (rede interna), e o resultado já chega aqui no getRemoteAddr().
     */
    public static String ip(HttpServletRequest request) {
        return request.getRemoteAddr();
    }
}
