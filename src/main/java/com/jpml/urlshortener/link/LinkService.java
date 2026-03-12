package com.jpml.urlshortener.link;

import com.jpml.urlshortener.common.BadRequestException;
import com.jpml.urlshortener.common.NotFoundException;
import com.jpml.urlshortener.config.AppProperties;
import com.jpml.urlshortener.link.dto.CreateLinkRequest;
import com.jpml.urlshortener.link.dto.CreateLinkResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LinkService {
    private final LinkRepository linkRepository;
    private final AppProperties props;

    @Transactional
    public CreateLinkResponse create(CreateLinkRequest req) {
        validateUrl(req.originalUrl());
        if (req.expiresAt() != null && req.expiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("expiresAt must be in the future");
        }

        Link link = new Link();
        link.setOriginalUrl(req.originalUrl());
        link.setExpiresAt(req.expiresAt());
        link.setEnabled(true);
        link.setCreatedBy(req.createdBy());

        // Generate code with retry on rare collisions (unique index enforces correctness).
        int attempts = 0;
        while (true) {
            attempts++;
            link.setCode(Base62.randomCode(props.codeLength()));
            try {
                Link saved = linkRepository.save(link);
                return toResponse(saved);
            } catch (DataIntegrityViolationException ex) {
                if (attempts >= 5) throw ex;
            }
        }
    }

    @Cacheable(cacheNames = "linkResolveCache", key = "#code", unless = "#result == null")
    public Link resolveActiveOrNull(String code) {
        if (code == null || code.isBlank()) return null;
        return linkRepository.findActiveByCode(code, Instant.now()).orElse(null);
    }

    public Link resolveActiveOrThrow(String code) {
        Link link = resolveActiveOrNull(code);
        if (link == null) throw new NotFoundException("Short code not found or expired");
        return link;
    }

    @CacheEvict(cacheNames = "linkResolveCache", key = "#code")
    public void evictResolveCache(String code) {
        // used for future update/disable endpoints
    }

    private CreateLinkResponse toResponse(Link link) {
        String shortUrl = props.baseUrl().replaceAll("/+$", "") + "/r/" + link.getCode();
        return new CreateLinkResponse(
                link.getId(),
                link.getCode(),
                shortUrl,
                link.getOriginalUrl(),
                link.getCreatedAt(),
                link.getExpiresAt(),
                link.isEnabled()
        );
    }

    private static void validateUrl(String url) {
        try {
            URI u = URI.create(url);
            String scheme = u.getScheme();
            if (scheme == null || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                throw new BadRequestException("originalUrl must be http(s)");
            }
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("originalUrl is invalid");
        }
    }
}


