package com.auth.api.core.access.application.port.in.link;

import com.auth.api.core.access.application.dto.command.LinkCommand;
import com.auth.api.core.access.domain.LinkDomain;

public interface CreateLinkUseCase {
    LinkDomain execute(String adminUserId, LinkCommand command);
}
