package com.example.vocabestimator.controller;

import com.example.vocabestimator.service.WordListCache;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/common")
public class CommonController {
    private final WordListCache cache;

    public CommonController(WordListCache cache) {
        this.cache = cache;
    }

    @PostMapping("/reload-cache")
    public ResponseEntity<String> reloadCache() {
        cache.reload();
        return ResponseEntity.ok("OK");
    }
}


