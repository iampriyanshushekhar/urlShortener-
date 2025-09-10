package com.example.shortener.click;

import com.example.shortener.url.Url;
import com.example.shortener.url.UrlRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
public class ClickController {

    private final ClickRepository clickRepository;
    private final UrlRepository urlRepository;

    public ClickController(ClickRepository clickRepository, UrlRepository urlRepository) {
        this.clickRepository = clickRepository;
        this.urlRepository = urlRepository;
    }

    @GetMapping("/api/clicks")
    public List<Click> clicksForUrls(@RequestParam("urlIds") List<Long> urlIds) {
        List<Url> urls = urlRepository.findAllById(urlIds);
        return clickRepository.findByUrlIn(urls);
    }

    @GetMapping("/api/clicks/{urlId}")
    public List<Click> clicksForUrl(@PathVariable Long urlId) {
        Url url = urlRepository.findById(urlId).orElseThrow();
        return clickRepository.findByUrl(url);
    }

    @GetMapping("/{code}")
    public ResponseEntity<Void> redirectAndRecord(@PathVariable("code") String code, HttpServletRequest request) {
        return urlRepository.findByShortUrlOrCustomUrl(code, code)
                .map(url -> {
                    Click click = new Click();
                    click.setUrl(url);
                    click.setCity(request.getHeader("X-City"));
                    click.setCountry(request.getHeader("X-Country"));
                    click.setDevice(request.getHeader("X-Device"));
                    clickRepository.save(click);
                    return ResponseEntity.status(302).location(URI.create(url.getOriginalUrl())).build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
