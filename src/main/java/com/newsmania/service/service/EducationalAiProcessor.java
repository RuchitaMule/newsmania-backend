////package com.newsmania.service.service;
////
////import com.newsmania.service.entity.Article;
////import com.newsmania.service.entity.ArticleMetadata;
////import com.newsmania.service.repository.ArticleMetadataRepository;
////import com.newsmania.service.repository.ArticleRepository;
////import jakarta.annotation.PostConstruct;
////import lombok.RequiredArgsConstructor;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.data.domain.PageRequest;
////import org.springframework.scheduling.annotation.Scheduled;
////import org.springframework.stereotype.Service;
////import org.springframework.transaction.annotation.Transactional;
////
////import java.util.List;
////import java.util.Map;
////
////@Service
////@RequiredArgsConstructor
////@Slf4j
////public class EducationalAiProcessor {
////
////    private final ArticleRepository articleRepository;
////    private final ArticleMetadataRepository metadataRepository;
////    private final AiService aiService;
////
////    @PostConstruct
////    public void init() {
////        // Run it in a separate thread so it doesn't block your server from starting
////        new Thread(() -> {
////            try {
////                Thread.sleep(5000); // Wait 5 seconds for the server to fully start
////                processUntaggedArticles();
////            } catch (InterruptedException e) {
////                e.printStackTrace();
////            }
////        }).start();
////    }
////
////    // Runs every 15 minutes (900,000 milliseconds)
////    @Scheduled(fixedRate = 900000)
////    @Transactional
////    public void processUntaggedArticles() {
////        log.info("Starting Background AI Educational Tagging...");
////
////
////        List<Article> untaggedArticles = articleRepository.findUntaggedArticles(PageRequest.of(0, 5));
////
////        if (untaggedArticles.isEmpty()) {
////            log.info("All articles are already tagged. AI is resting.");
////            return;
////        }
////
////        int successCount = 0;
////
////        for (Article article : untaggedArticles) {
////            try {
////                Map<String, String> aiData = aiService.generateSummaryAndSentiment(article.getOriginalContent());
////
////                // Save the data to the database
////                ArticleMetadata newMetadata = ArticleMetadata.builder()
////                        .article(article)
////                        .aiSummary(aiData.get("summary"))
////                        .sentiment(aiData.get("sentiment"))
////                        .examRelevance(aiData.get("examRelevance"))
////                        .keyVocabulary(aiData.get("keyVocabulary"))
////                        .build();
////
////                metadataRepository.save(newMetadata);
////                successCount++;
////
////                // Pause for 3 seconds between requests to avoid hitting Google's "Too Many Requests" error
////                Thread.sleep(3000);
////
////            } catch (Exception e) {
////                log.error("Failed to process article ID: {}", article.getArticleId(), e);
////            }
////        }
////
////        log.info("Background AI Tagging complete. Successfully processed {} articles.", successCount);
////    }
////}
//
//
//
//// File: service/service/EducationalAiProcessor.java
//package com.newsmania.service.service;
//
//import com.newsmania.service.entity.Article;
//import com.newsmania.service.entity.ArticleMetadata;
//import com.newsmania.service.repository.ArticleRepository;
//import com.newsmania.service.repository.ArticleMetadataRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Map;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class EducationalAiProcessor {
//
//    private final ArticleRepository articleRepository;
//    private final ArticleMetadataRepository articleMetadataRepository;
//    private final AiService aiService;
//
//    // Runs every 2 minutes (120,000 milliseconds)
//
//    @Transactional
//    public void processUntaggedArticles() {
//        // Fetch 5 articles that don't have metadata yet (adjust your custom query method if named differently)
////        List<Article> untaggedArticles = articleRepository.findTop5ByMetadataIsNull();
//        // NEW LINE: Using your exact repository method and asking for Page 0, Size 5
//        List<Article> untaggedArticles = articleRepository.findUntaggedArticles(PageRequest.of(0, 5));
//
//        if (untaggedArticles.isEmpty()) {
//            return; // Nothing to process, silently exit
//        }
//
//        log.info("Found {} untagged articles. Starting background AI analysis...", untaggedArticles.size());
//
//        for (Article article : untaggedArticles) {
//            try {
//                // 1. Ask Gemini for the data
//                Map<String, String> aiData = aiService.generateSummaryAndSentiment(article.getOriginalContent());
//
//                // 2. THE CIRCUIT BREAKER (Fail-Safe)
//                // If the AiService returns null OR our fallback string, we know the API failed/rate-limited.
//                if (aiData == null || "Summary not available.".equals(aiData.get("summary"))) {
//                    log.warn("⚠️ API Rate Limit or Error hit. Tripping the Circuit Breaker! Stopping the background process to prevent saving bad data.");
//                    break; // This completely breaks the loop. We will try these remaining articles again in 2 minutes.
//                }
//
//                // 3. Save the perfect data to the database
//                ArticleMetadata metadata = new ArticleMetadata();
//                metadata.setArticle(article);
//                metadata.setAiSummary(aiData.get("summary"));
//                metadata.setSentiment(aiData.get("sentiment"));
//                metadata.setExamRelevance(aiData.get("examRelevance"));
//                metadata.setKeyVocabulary(aiData.get("keyVocabulary"));
//                metadata.setGeneratedAt(LocalDateTime.now());
//
//                // Set timeline context if you have it, or leave null/empty
//                metadata.setTimelineContext("Recent Development");
//
//                articleMetadataRepository.save(metadata);
//                log.info("✅ Successfully analyzed and saved metadata for Article: {}", article.getArticleId());
//
//                // 4. THE COOLDOWN TIMER
//                // Wait 15 seconds before asking Gemini for the next article so we don't trigger a DDoS block.
//                log.info("⏳ Cooldown active: Waiting 15 seconds before next API call...");
//                Thread.sleep(15000);
//
//            } catch (InterruptedException e) {
//                log.error("Processor sleep was interrupted.");
//                Thread.currentThread().interrupt(); // Restore interrupted state
//                break; // Break the loop if the server is shutting down
//            } catch (Exception e) {
//                log.error("Unexpected error processing article {}. Tripping Circuit Breaker.", article.getArticleId(), e);
//                break; // Break on any weird database or parsing errors
//            }
//        }
//
//        log.info("Background AI Tagging cycle finished.");
//    }
//}


package com.newsmania.service.service;

import com.newsmania.service.entity.Article;
import com.newsmania.service.entity.ArticleMetadata;
import com.newsmania.service.repository.ArticleRepository;
import com.newsmania.service.repository.ArticleMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EducationalAiProcessor {

    private final ArticleRepository articleRepository;
    private final ArticleMetadataRepository articleMetadataRepository;
    private final AiService aiService;

    // 🚀 THE DRIP ENGINE: Runs exactly once every 60 seconds (60,000 ms)
    @Scheduled(fixedDelay = 600000)
    @Transactional
    public void processSingleUntaggedArticle() {

        // 1. Fetch EXACTLY ONE untagged article
        List<Article> untaggedArticles = articleRepository.findUntaggedArticles(PageRequest.of(0, 1));

        if (untaggedArticles.isEmpty()) {
            // No logs here, otherwise it will spam your terminal every minute when caught up
            return;
        }

        Article article = untaggedArticles.get(0);
        log.info("Analyzing Article ID: {}...", article.getArticleId());

        try {
            // 2. Ask Gemini for the data
            Map<String, String> aiData = aiService.generateSummaryAndSentiment(article.getOriginalContent());

            // 3. Graceful Failure (If API limits are hit, it just skips and tries again in 1 minute)
            if (aiData == null || "Summary not available.".equals(aiData.get("summary"))) {
                log.warn("⚠️ AI returned empty data. API limit may be reached. Will retry in 60 seconds.");
                return;
            }

            // 4. Save the perfect data
            ArticleMetadata metadata = new ArticleMetadata();
            metadata.setArticle(article);
            metadata.setAiSummary(aiData.get("summary"));
            metadata.setSentiment(aiData.get("sentiment"));
            metadata.setExamRelevance(aiData.get("examRelevance"));
            metadata.setKeyVocabulary(aiData.get("keyVocabulary"));
            metadata.setGeneratedAt(LocalDateTime.now());
            metadata.setTimelineContext("Recent Development");

            articleMetadataRepository.save(metadata);
            log.info("✅ Successfully saved study notes for: {}", article.getTitle());

        } catch (Exception e) {
            log.error("Unexpected error processing article {}. Skipping for now.", article.getArticleId(), e);
        }
    }
}