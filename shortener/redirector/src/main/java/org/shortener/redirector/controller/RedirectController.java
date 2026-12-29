package org.shortener.redirector.controller;

import lombok.RequiredArgsConstructor;
import org.shortener.redirector.repository.UrlMappingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class RedirectController {

    private final UrlMappingRepository repository;

    @GetMapping("/api/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        var mapping = repository.findByShortCode(code);
        if (mapping.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(mapping.get().getOriginalUrl()))
                .build();
    }
}
