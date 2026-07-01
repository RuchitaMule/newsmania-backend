package com.newsmania.service.service;

import com.newsmania.service.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataCleanupService {

    private final ArticleRepository articleRepository;

    // Runs once every 24 hours (86400000 milliseconds)
    @Scheduled(fixedRate = 86400000)
    public void deleteOldNews() {
        log.info("Starting database cleanup: Removing articles older than 7 days...");

        // Calculate the date 7 days ago
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);

        try {
            articleRepository.deleteByPublishedAtBefore(sevenDaysAgo);
            log.info("Database cleanup completed successfully.");
        } catch (Exception e) {
            log.error("Failed to clean up old articles", e);
        }
    }
}