
package com.newsmania.service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newsmania.service.entity.Article;
import com.newsmania.service.entity.Category;
import com.newsmania.service.entity.NewsSource;
import com.newsmania.service.repository.ArticleRepository;
import com.newsmania.service.repository.CategoryRepository;
import com.newsmania.service.repository.NewsSourceRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LiveFeedService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final NewsSourceRepository newsSourceRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gnews.api.key}")
    private String gnewsApiKey;

    // 🚀 1. RUNS IMMEDIATELY ON STARTUP FOR YOUR DEMO
    @PostConstruct
    public void fetchInitialLiveNewsOnStartup() {
        log.info("🚀 EMERGENCY STARTUP: Fetching Live News right now for the demo!");
        fetchHourlyLiveNews();
    }

    // ⏳ 2. RUNS AT MINUTE 0 OF EVERY HOUR (e.g., 12:00, 1:00, 2:00)
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void fetchHourlyLiveNews() {
        log.info("🌐 Waking up: Fetching Hourly Live Feed from GNews...");

        try {
            String url = "https://gnews.io/api/v4/top-headlines?category=nation&lang=en&country=in&apikey=" + gnewsApiKey;
            String response = restTemplate.getForObject(url, String.class);
            JsonNode articlesNode = objectMapper.readTree(response).path("articles");

            Category liveCategory = categoryRepository.findByCategoryName("Live News")
                    .orElseGet(() -> categoryRepository.save(Category.builder().categoryName("Live News").build()));

            int savedCount = 0;

            for (JsonNode node : articlesNode) {
                String contentUrl = node.path("url").asText();

                if (articleRepository.findByContentUrl(contentUrl).isEmpty()) {

//                    String sourceName = node.path("source").path("name").asText();
                    String sourceName = "NEWSMANIA Express";
                    NewsSource source = newsSourceRepository.findBySourceName(sourceName)
                            .orElseGet(() -> newsSourceRepository.save(NewsSource.builder()
                                    .sourceName(sourceName)
                                    .language("English")
                                    .rssFeedUrl("api://gnews") // 🚀 THE FIX: Give the database the URL it demands!
                                    .build()));

                    String publishedStr = node.path("publishedAt").asText();
                    LocalDateTime publishedAt = ZonedDateTime.parse(publishedStr).withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();

                    Article newArticle = Article.builder()
                            .title(node.path("title").asText())
                            .originalContent(node.path("content").asText())
                            .contentUrl(contentUrl)
                            .source(source)
                            .category(liveCategory)
                            .edition(null) // NULL EDITION: Flags this for the 5-day auto-delete script!
                            .publishedAt(publishedAt)
                            .build();

                    articleRepository.save(newArticle);
                    savedCount++;
                }
            }
            log.info("✅ Hourly Live Feed complete. Saved {} new breaking stories.", savedCount);

        } catch (Exception e) {
            log.error("❌ Failed to fetch GNews hourly feed", e);
        }
    }
}