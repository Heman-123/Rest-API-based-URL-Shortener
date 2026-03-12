package com.jpml.urlshortener.link;

import com.jpml.urlshortener.link.dto.CreateLinkRequest;
import com.jpml.urlshortener.link.dto.CreateLinkResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/links")
public class LinkController {
    private final LinkService linkService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateLinkResponse create(@Valid @RequestBody CreateLinkRequest request) {
        return linkService.create(request);
    }
}


