package org.shortener.redirector.model;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Table(name = "url_mapping")
@Getter
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String shortCode;

    @Column(nullable = false, length = 2048)
    private String originalUrl;
}
