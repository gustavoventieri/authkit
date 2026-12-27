package com.auth.api.core.access.application.port.in.link;

import com.auth.api.core.access.application.dto.command.LinkCommand;
import com.auth.api.core.access.domain.LinkDomain;

public interface UpdateLinkUseCase {
    LinkDomain execute(String adminUserId, Long linkId, LinkCommand command);
}
