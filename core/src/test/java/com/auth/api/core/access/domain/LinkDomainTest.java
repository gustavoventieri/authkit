package com.auth.api.core.access.domain;

import com.auth.api.core.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LinkDomainTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "javascript:alert(1)",
            "JavaScript:alert(1)",
            "data:text/html,<script>alert(1)</script>",
            "ftp://files.example.com",
            "//example.com",
            "/relative/path",
            "https://",
            "not a url"
    })
    void rejectsUnsafeOrRelativeUrls(String url) {
        assertThrows(BusinessException.class, () -> create(url));
    }

    @Test
    void acceptsHttpAndHttpsUrls() {
        assertEquals("https://financial.com", create("https://financial.com").url());
        assertEquals("http://arts.com/gallery?x=1", create("  http://arts.com/gallery?x=1 ").url());
    }

    @Test
    void blankDescriptionBecomesNullAndNameIsRequired() {
        assertNull(LinkDomain.create("Arts", "https://arts.com", "  ", null, true, Set.of(), Set.of()).description());
        assertThrows(BusinessException.class,
                () -> LinkDomain.create(" ", "https://arts.com", null, null, true, Set.of(), Set.of()));
    }

    @Test
    void tagIsOneOptionalWord() {
        assertEquals("Finance", LinkDomain.create("Arts", "https://arts.com", null, "  Finance ", true, Set.of(), Set.of()).tag());
        assertEquals("Café-2", LinkDomain.create("Arts", "https://arts.com", null, "Café-2", true, Set.of(), Set.of()).tag());
        assertNull(LinkDomain.create("Arts", "https://arts.com", null, " ", true, Set.of(), Set.of()).tag());
        assertThrows(BusinessException.class,
                () -> LinkDomain.create("Arts", "https://arts.com", null, "two words", true, Set.of(), Set.of()));
        assertThrows(BusinessException.class,
                () -> LinkDomain.create("Arts", "https://arts.com", null, "a".repeat(25), true, Set.of(), Set.of()));
    }

    private static LinkDomain create(String url) {
        return LinkDomain.create("Link", url, null, null, true, Set.of(), Set.of("arts"));
    }
}
