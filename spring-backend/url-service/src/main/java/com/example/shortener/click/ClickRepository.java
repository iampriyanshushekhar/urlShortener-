package com.example.shortener.click;

import com.example.shortener.url.Url;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClickRepository extends JpaRepository<Click, Long> {
    List<Click> findByUrlIn(List<Url> urls);

    List<Click> findByUrl(Url url);
}
