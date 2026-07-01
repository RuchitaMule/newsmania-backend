//// File: service/service/TranslationService.java
//package com.newsmania.service.service;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.newsmania.service.entity.Article;
//import com.newsmania.service.entity.TranslatedArticle;
//import com.newsmania.service.repository.ArticleRepository;
//import com.newsmania.service.repository.TranslatedArticleRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.client.RestTemplate;
//
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class TranslationService {
//
//    private final TranslatedArticleRepository translatedArticleRepository;
//    private final ArticleRepository articleRepository;
//    private final RestTemplate restTemplate = new RestTemplate();
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    // Reusing your existing Gemini Key!
//    @Value("${gemini.api.key}")
//    private String geminiApiKey;
//
////    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=";
////    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=";
//// Use the universally supported gemini-pro model
////private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=";
//
//    // Updated to the newest active Gemini model
//    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";
//    @Transactional
//    public TranslatedArticle getOrTranslateArticle(UUID articleId, String targetLanguage) {
//        // 1. Check the Database Cache First
//        Optional<TranslatedArticle> cachedTranslation =
//                translatedArticleRepository.findByArticle_ArticleIdAndLanguageCode(articleId, targetLanguage);
//
//        if (cachedTranslation.isPresent()) {
//            log.info("Serving {} translation from DB Cache for Article: {}", targetLanguage, articleId);
//            return cachedTranslation.get();
//        }
//
//        // 2. Fetch original article
//        Article originalArticle = articleRepository.findById(articleId)
//                .orElseThrow(() -> new RuntimeException("Article not found"));
//
//        log.info("Calling Gemini to translate Article {} into {}", articleId, targetLanguage);
//
//        // 3. Ask Gemini to Translate
//        String translatedTitle = askGeminiToTranslate(originalArticle.getTitle(), targetLanguage);
//        String translatedContent = askGeminiToTranslate(originalArticle.getOriginalContent(), targetLanguage);
//
//        // 4. Save to Database Cache forever
//        TranslatedArticle newTranslation = TranslatedArticle.builder()
//                .article(originalArticle)
//                .languageCode(targetLanguage)
//                .translatedTitle(translatedTitle)
//                .translatedContent(translatedContent)
//                .build();
//
//        return translatedArticleRepository.save(newTranslation);
//    }
//
//    private String askGeminiToTranslate(String text, String language) {
//        if (text == null || text.trim().isEmpty()) return "";
//
//        String prompt = "You are a professional translator. Translate the following text into " + language + ". " +
//                "Provide ONLY the translated text, with no additional comments or formatting. \n\nText: " + text;
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//
//        String requestBody = "{\"contents\": [{\"parts\": [{\"text\": \"" + prompt.replace("\"", "\\\"").replace("\n", "\\n") + "\"}]}]}";
//        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);
//
//        try {
//            String response = restTemplate.postForObject(GEMINI_API_URL + geminiApiKey, request, String.class);
//            JsonNode rootNode = objectMapper.readTree(response);
//            return rootNode.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText().trim();
////        } catch (Exception e) {
////            log.error("Gemini Translation failed: ", e);
////            throw new RuntimeException("Failed to translate via Gemini.");
//        } catch (org.springframework.web.client.HttpClientErrorException e) {
//            log.error("Gemini API Error: {}", e.getResponseBodyAsString());
//            throw new RuntimeException("Failed to translate via Gemini.");
//        } catch (Exception e) {
//            log.error("Gemini Translation failed: ", e);
//            throw new RuntimeException("Failed to translate via Gemini.");
//        }
//
//
//
//    }
//}



// File: service/service/TranslationService.java
package com.newsmania.service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newsmania.service.entity.Article;
import com.newsmania.service.entity.TranslatedArticle;
import com.newsmania.service.repository.ArticleRepository;
import com.newsmania.service.repository.TranslatedArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TranslationService {

    private final TranslatedArticleRepository translatedArticleRepository;
    private final ArticleRepository articleRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Mapping our simple language codes (like 'Marathi') to Google's strict ISO codes
    private String getGoogleLangCode(String language) {
        return switch (language.toLowerCase()) {
            case "marathi" -> "mr";
            case "hindi" -> "hi";
            case "gujarati" -> "gu";
            case "tamil" -> "ta";
            default -> "en";
        };
    }

    @Transactional
    public TranslatedArticle getOrTranslateArticle(UUID articleId, String targetLanguage) {
        // 1. Check the Database Cache First
        Optional<TranslatedArticle> cachedTranslation =
                translatedArticleRepository.findByArticle_ArticleIdAndLanguageCode(articleId, targetLanguage);

        if (cachedTranslation.isPresent()) {
            log.info("Serving {} translation from DB Cache for Article: {}", targetLanguage, articleId);
            return cachedTranslation.get();
        }

        // 2. Fetch original article
        Article originalArticle = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        log.info("Calling Public Google Translate API for Article {} into {}", articleId, targetLanguage);
        String langCode = getGoogleLangCode(targetLanguage);

        // 3. Translate using the Public API
        String translatedTitle = translateWithPublicApi(originalArticle.getTitle(), langCode);
        String translatedContent = translateWithPublicApi(originalArticle.getOriginalContent(), langCode);

        // 4. Save to Database Cache
        TranslatedArticle newTranslation = TranslatedArticle.builder()
                .article(originalArticle)
                .languageCode(targetLanguage)
                .translatedTitle(translatedTitle)
                .translatedContent(translatedContent)
                .build();

        return translatedArticleRepository.save(newTranslation);
    }

    private String translateWithPublicApi(String text, String targetLangCode) {
        if (text == null || text.trim().isEmpty()) return "";

        try {
            // The secret public endpoint
            String url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=" + targetLangCode + "&dt=t";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            // We use POST so we can send long article content without hitting URL length limits
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            map.add("q", text);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
            String response = restTemplate.postForObject(url, request, String.class);

            // Google returns a weird nested array: [[["Translated text", "Original text"]]]
            // We have to loop through the chunks to build the full article
            JsonNode root = objectMapper.readTree(response);
            JsonNode sentences = root.get(0);

            StringBuilder fullTranslation = new StringBuilder();
            for (JsonNode sentence : sentences) {
                fullTranslation.append(sentence.get(0).asText());
            }

            return fullTranslation.toString().trim();

        } catch (Exception e) {
            log.error("Public Translation API failed: ", e);
            throw new RuntimeException("Failed to translate via Public API.");
        }
    }
}