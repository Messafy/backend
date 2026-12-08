package com.luispiquinrey.backend.share.ratelimit;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record ClientAddress(String value) {

    public ClientAddress {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("client address cannot be blank");
        }
        value = value.strip();
    }
}
