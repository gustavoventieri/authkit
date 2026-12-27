package com.auth.api.core.access.application.port.in.link;

public interface DeleteLinkUseCase {
    void execute(String adminUserId, Long linkId);
}
