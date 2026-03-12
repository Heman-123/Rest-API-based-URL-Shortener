package com.jpml.urlshortener.link.dto;

import java.time.Instant;

public record CreateLinkResponse(
        long id,
        String code,
        String shortUrl,
        String originalUrl,
        Instant createdAt,
        Instant expiresAt,
        boolean enabled
) {}


