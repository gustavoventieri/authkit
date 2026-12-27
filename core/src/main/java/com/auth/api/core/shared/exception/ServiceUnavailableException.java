package com.auth.api.core.shared.exception;

/**
 * Uma dependência de infraestrutura necessária para a operação está indisponível (ex.: Redis da
 * blacklist). A requisição é recusada em vez de seguir sem a checagem; mapeada para HTTP 503.
 */
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
