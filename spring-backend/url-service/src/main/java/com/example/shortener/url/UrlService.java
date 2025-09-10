package com.example.shortener.url;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class UrlService {

    private final UrlRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();

    public UrlService(UrlRepository repository) {
        this.repository = repository;
    }

    public List<Url> listByUser(String userId) {
        return repository.findByUserId(userId);
    }

    public Optional<Url> getByIdForUser(Long id, String userId) {
        return repository.findByIdAndUserId(id, userId);
    }

    public Optional<Url> resolveByCode(String code) {
        return repository.findByShortUrlOrCustomUrl(code, code);
    }

    @Transactional
    public Url create(String userId, String title, String originalUrl, String customUrl, String qr) {
        Url url = new Url();
        url.setUserId(userId);
        url.setTitle(title);
        url.setOriginalUrl(originalUrl);
        url.setCustomUrl(customUrl);
        url.setShortUrl(generateShortCode());
        url.setQr(qr);
        return repository.save(url);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private String generateShortCode() {
        byte[] buffer = new byte[4];
        secureRandom.nextBytes(buffer);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
        if (code.length() > 8) {
            code = code.substring(0, 8);
        }
        return code;
    }
}
