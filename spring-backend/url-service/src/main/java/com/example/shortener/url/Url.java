package com.example.shortener.url;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "urls")
@Getter
@Setter
@NoArgsConstructor
public class Url {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userId;

    private String title;

    @NotBlank
    @Column(name = "original_url", nullable = false, length = 2000)
    private String originalUrl;

    @Column(name = "custom_url", unique = true)
    private String customUrl;

    @Column(name = "short_url", nullable = false, unique = true)
    private String shortUrl;

    private String qr;
}
