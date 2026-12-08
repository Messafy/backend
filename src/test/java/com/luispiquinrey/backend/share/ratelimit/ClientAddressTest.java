package com.luispiquinrey.backend.share.ratelimit;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientAddressTest {

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldThrowIfBlank() {
        assertThrows(IllegalArgumentException.class, () -> new ClientAddress(null));
        assertThrows(IllegalArgumentException.class, () -> new ClientAddress(" "));
    }

    @Test
    @Timeout(1)
    @Tag("rateLimit")
    void shouldStripWhitespace() {
        assertEquals("203.0.113.7", new ClientAddress(" 203.0.113.7 ").value());
    }
}
