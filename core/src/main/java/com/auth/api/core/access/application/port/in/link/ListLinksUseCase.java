package com.auth.api.core.access.application.port.in.link;

import com.auth.api.core.access.domain.LinkDomain;

import java.util.List;

public interface ListLinksUseCase {
    List<LinkDomain> execute();
}
