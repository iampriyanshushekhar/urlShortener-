package com.example.shortener.url;

import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/urls")
@Validated
public class UrlController {

    private final UrlService service;

    public UrlController(UrlService service) {
        this.service = service;
    }

    @GetMapping
    public List<Url> list(@RequestParam("user_id") String userId) {
        return service.listByUser(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Url> get(@PathVariable Long id, @RequestParam("user_id") String userId) {
        return service.getByIdForUser(id, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Url> create(@RequestBody CreateUrlRequest request) {
        Url saved = service.create(request.userId(), request.title(), request.longUrl(), request.customUrl(),
                request.qr());
        return ResponseEntity.created(URI.create("/api/urls/" + saved.getId())).body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/resolve/{code}")
    public ResponseEntity<Map<String, Object>> resolve(@PathVariable("code") String code) {
        Optional<Url> url = service.resolveByCode(code);
        return url
                .<ResponseEntity<Map<String, Object>>>map(value -> ResponseEntity.ok(Map.of(
                        "id", value.getId(),
                        "originalUrl", value.getOriginalUrl())))
                .orElse(ResponseEntity.notFound().build());
    }

    public record CreateUrlRequest(
            @NotBlank String title,
            @NotBlank String longUrl,
            String customUrl,
            @NotBlank String userId,
            String qr) {
    }
}
