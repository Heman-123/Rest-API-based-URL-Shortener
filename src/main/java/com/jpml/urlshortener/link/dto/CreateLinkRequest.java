package com.jpml.urlshortener.link.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;

public record CreateLinkRequest(
        @NotBlank @URL @Size(max = 2048) String originalUrl,
        Instant expiresAt,
        @Size(max = 128) String createdBy
) {}


