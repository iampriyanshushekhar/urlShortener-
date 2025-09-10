package com.example.shortener.url;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UrlRepository extends JpaRepository<Url, Long> {
    List<Url> findByUserId(String userId);

    Optional<Url> findByIdAndUserId(Long id, String userId);

    Optional<Url> findByShortUrlOrCustomUrl(String shortUrl, String customUrl);
}
