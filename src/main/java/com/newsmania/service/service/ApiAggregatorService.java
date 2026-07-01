package com.newsmania.service.service;

//package com.newsmania.service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newsmania.service.entity.Article;
import com.newsmania.service.entity.Category;
import com.newsmania.service.entity.Edition;
import com.newsmania.service.entity.NewsSource;
import com.newsmania.service.repository.ArticleRepository;
import com.newsmania.service.repository.CategoryRepository;
import com.newsmania.service.repository.EditionRepository;
import com.newsmania.service.repository.NewsSourceRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiAggregatorService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final EditionRepository editionRepository;
    private final NewsSourceRepository newsSourceRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gnews.api.key}")
    private String apiKey;

    // Uncomment the @PostConstruct below if you want to test it immediately when the app starts
     @PostConstruct
     public void init() { fetchHindiNews(); }

    // Runs every 4 hours (14400000 ms) to save free tier API quota
    @Scheduled(fixedRate = 14400000)
    public void fetchHindiNews() {
        log.info("Starting JSON API Aggregation from GNews...");

        // Fetch Top General News in Hindi from India
        String url = "https://gnews.io/api/v4/top-headlines?category=general&lang=hi&country=in&apikey=" + apiKey;

        try {
            String jsonResponse = restTemplate.getForObject(url, String.class);
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            JsonNode articlesArray = rootNode.path("articles");

            // Define where these articles belong in our database
            String categoryName = "National";
            String editionName = "India";
            String language = "Hindi";

            Category category = categoryRepository.findByCategoryName(categoryName)
                    .orElseGet(() -> categoryRepository.save(Category.builder().categoryName(categoryName).build()));

            Edition edition = editionRepository.findByEditionName(editionName)
                    .orElseGet(() -> editionRepository.save(Edition.builder().editionName(editionName).build()));

            int savedCount = 0;

            for (JsonNode articleNode : articlesArray) {
                String articleUrl = articleNode.path("url").asText();

                // Prevent duplicates
                Optional<Article> existingArticle = articleRepository.findByContentUrl(articleUrl);
                if (existingArticle.isEmpty()) {

                    String title = articleNode.path("title").asText();
                    String content = articleNode.path("content").asText();
                    String sourceName = articleNode.path("source").path("name").asText();
                    String sourceUrl = articleNode.path("source").path("url").asText();
                    String publishedAtStr = articleNode.path("publishedAt").asText();

                    // If content is missing, fallback to description
                    if (content.isEmpty() || content.equals("null")) {
                        content = articleNode.path("description").asText();
                    }

                    // Ensure we have enough text
                    if (content == null || content.length() < 30) {
                        continue;
                    }

                    // Dynamically resolve the source (since GNews gives us articles from many different publishers)
                    NewsSource source = newsSourceRepository.findBySourceName(sourceName)
                            .orElseGet(() -> newsSourceRepository.save(NewsSource.builder()
                                    .sourceName(sourceName)
                                    .rssFeedUrl(sourceUrl) // Reusing this field for base URL
                                    .language(language)
                                    .build()));

                    // Parse the ISO 8601 date from GNews
                    LocalDateTime publishedAt = Instant.parse(publishedAtStr)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();

                    Article newArticle = Article.builder()
                            .title(title)
                            .originalContent(content)
                            .contentUrl(articleUrl)
                            .source(source)
                            .category(category)
                            .edition(edition)
                            .publishedAt(publishedAt)
                            .build();

                    articleRepository.save(newArticle);
                    savedCount++;
                }
            }
            log.info("Successfully saved {} NEW Hindi articles via GNews API", savedCount);

        } catch (Exception e) {
            log.error("Failed to fetch JSON from GNews API", e);
        }
    }
}
