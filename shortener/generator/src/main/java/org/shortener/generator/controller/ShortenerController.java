package org.shortener.generator.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.shortener.generator.model.UrlMapping;
import org.shortener.generator.service.ShortenerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ShortenerController {

    private final ShortenerService service;

    @PostMapping("/shorten")
    public ResponseEntity<Response> shorten(@Valid @RequestBody Request body) {
        UrlMapping mapping = service.shorten(body.url());
        return ResponseEntity.ok(new Response(mapping.getShortCode(), "http://localhost:8080/api/" + mapping.getShortCode()));
    }

    record Request(@NotBlank String url) {}
    record Response(String shortCode, String shortUrl) {}
}
