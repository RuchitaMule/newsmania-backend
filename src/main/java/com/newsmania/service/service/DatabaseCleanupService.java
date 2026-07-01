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
public class DatabaseCleanupService {

    private final ArticleRepository articleRepository;

    // Runs every day at exactly midnight (00:00:00)
    @Scheduled(cron = "0 0 0 * * ?")
    public void performDatabaseGarbageCollection() {
        log.info("🧹 Starting midnight database cleanup...");

        LocalDateTime fiveDaysAgo = LocalDateTime.now().minusDays(5);
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        try {
            // 1. Delete old live feeds (protecting bookmarks)
            articleRepository.cleanUpOldLiveFeeds(fiveDaysAgo);
            log.info("✅ Cleaned up unbookmarked Live Feed articles older than 5 days.");

            // 2. Delete old print editions (protecting bookmarks)
            articleRepository.cleanUpOldEditions(thirtyDaysAgo);
            log.info("✅ Cleaned up unbookmarked Newspaper Editions older than 30 days.");

        } catch (Exception e) {
            log.error("❌ Database cleanup failed: ", e);
        }

        log.info("🧹 Database cleanup finished.");
    }
}