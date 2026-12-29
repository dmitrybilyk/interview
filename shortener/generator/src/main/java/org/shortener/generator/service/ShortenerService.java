package org.shortener.generator.service;

import lombok.RequiredArgsConstructor;
import org.shortener.generator.model.UrlMapping;
import org.shortener.generator.repository.UrlMappingRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShortenerService {

    private static final int CODE_LENGTH = 6;

    private final UrlMappingRepository repository;

    public UrlMapping shorten(String originalUrl) {
        return repository.findByOriginalUrl(originalUrl)
                .orElseGet(() -> repository.save(new UrlMapping(generateCode(), originalUrl)));
    }

    private String generateCode() {
        String code;
        do {
            code = UUID.randomUUID().toString().replace("-", "").substring(0, CODE_LENGTH);
        } while (repository.existsByShortCode(code));
        return code;
    }
}
