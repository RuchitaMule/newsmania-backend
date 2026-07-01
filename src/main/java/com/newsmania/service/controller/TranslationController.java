// File: service/controller/TranslationController.java
package com.newsmania.service.controller;

import com.newsmania.service.entity.TranslatedArticle;
import com.newsmania.service.service.TranslationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/translations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TranslationController {

    private final TranslationService translationService;

    // Example URL: GET /api/translations/123e4567-e89b-12d3?lang=Marathi
    @GetMapping("/{articleId}")
    public ResponseEntity<Map<String, String>> getTranslation(
            @PathVariable UUID articleId,
            @RequestParam("lang") String targetLanguage) {

        TranslatedArticle translatedArticle = translationService.getOrTranslateArticle(articleId, targetLanguage);

        // We return just the translated title and content to Flutter
        return ResponseEntity.ok(Map.of(
                "translatedTitle", translatedArticle.getTranslatedTitle(),
                "translatedContent", translatedArticle.getTranslatedContent(),
                "language", translatedArticle.getLanguageCode()
        ));
    }
}