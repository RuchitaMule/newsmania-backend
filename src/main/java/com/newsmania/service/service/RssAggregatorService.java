
package com.newsmania.service.service;

import com.newsmania.service.entity.Article;
import com.newsmania.service.entity.Category;
import com.newsmania.service.entity.Edition;
import com.newsmania.service.entity.NewsSource;
import com.newsmania.service.repository.ArticleRepository;
import com.newsmania.service.repository.CategoryRepository;
import com.newsmania.service.repository.EditionRepository;
import com.newsmania.service.repository.NewsSourceRepository;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RssAggregatorService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final EditionRepository editionRepository;
    private final NewsSourceRepository newsSourceRepository;

    // 🚀 1. RUNS IMMEDIATELY ON STARTUP FOR YOUR DEMO
    @PostConstruct
    public void init() {
        log.info("🚀 EMERGENCY STARTUP: Fetching Daily Newspapers right now so the app isn't empty!");
        aggregateNews();
    }

    // ⏳ 2. RUNS EVERY DAY AT 6:00 AM (Ongoing Schedule)
    @Scheduled(cron = "0 0 6 * * ?")
    public void aggregateNews() {
        log.info("Starting Multi-Dimensional RSS Aggregation with Relational Linking...");

        // --- ENGLISH HEADLINES ---
        fetchFromRss("https://www.thehindu.com/news/national/feeder/default.rss", "The Hindu", "National", "English", "India");
        fetchFromRss("https://www.thehindu.com/news/international/feeder/default.rss", "The Hindu", "World", "English", "Global");
        fetchFromRss("https://www.thehindu.com/sport/feeder/default.rss", "The Hindu", "Sports", "English", "India");
        fetchFromRss("https://www.thehindu.com/sci-tech/technology/feeder/default.rss", "The Hindu", "Science", "English", "India");
        fetchFromRss("https://www.thehindu.com/education/feeder/default.rss", "The Hindu", "Education", "English", "India");

        // ADDED: LiveMint for better Economy/Business News
        fetchFromRss("https://www.livemint.com/rss/markets", "LiveMint", "Economy", "English", "India");

        // --- MARATHI HEADLINES ---
        fetchFromRss("https://www.loksatta.com/maharashtra/feed/", "Loksatta", "State", "Marathi", "Maharashtra");
        // ADDED: ABP Majha (Highly stable Marathi feed)
        fetchFromRss("https://marathi.abplive.com/home/feed", "ABP Majha", "State", "Marathi", "Maharashtra");

        // --- HINDI HEADLINES ---
        fetchFromRss("https://feeds.feedburner.com/ndtvkhabar-top-stories", "NDTV India", "National", "Hindi", "India");
        fetchFromRss("https://www.abplive.com/home/feed", "ABP News", "National", "Hindi", "India");
        // 🚀 NEW: KIDS EDITION (BALMITRA) HACK 🚀
        // We use a safe, educational English feed but name it "Balmitra" in our database!
//        fetchFromRss("https://teachingkidsnews.com/feed/", "Balmitra", "Education", "English", "Kids Edition");
        // Using CBBC Newsround: The gold standard for kids' news (Gaming, Animals, Movies, Weird Facts)
        fetchFromRss("https://feeds.bbci.co.uk/newsround/rss.xml", "Balmitra", "Fun & Learn", "English", "Kids Edition");

        log.info("Finished Multi-Dimensional RSS Aggregation.");
    }

    private void fetchFromRss(String feedUrl, String sourceName, String categoryName, String language, String editionName) {
        log.info("Fetching {} news from: {}", sourceName, feedUrl);
        try {
            URL url = new URL(feedUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // ADVANCED BROWSER DISGUISE
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
            connection.setRequestProperty("Accept", "application/rss+xml, application/xml, text/xml, */*");
            connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            int responseCode = connection.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) {
                log.warn("Failed to fetch from {}. Server returned HTTP response code: {}", sourceName, responseCode);
                return;
            }

            // READ THE RAW XML MANUALLY
            StringBuilder response = new StringBuilder();
            try (BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine).append("\n");
                }
            }

            String xmlContent = response.toString();

            // --- CRITICAL XML FIXES ---
            xmlContent = xmlContent.replaceAll("<!DOCTYPE[^>]*>", "");
            xmlContent = xmlContent.replaceAll("&(?![a-zA-Z]{2,6};|#[0-9]{1,5};)", "&amp;");

            // PARSE THE CLEANED XML
            SyndFeedInput input = new SyndFeedInput();
            SyndFeed feed = input.build(new StringReader(xmlContent));

            // Dynamic Entity Resolution (Find or Create)
            Category category = categoryRepository.findByCategoryName(categoryName)
                    .orElseGet(() -> categoryRepository.save(Category.builder().categoryName(categoryName).build()));

            Edition edition = editionRepository.findByEditionName(editionName)
                    .orElseGet(() -> editionRepository.save(Edition.builder().editionName(editionName).build()));

            NewsSource source = newsSourceRepository.findByRssFeedUrl(feedUrl)
                    .orElseGet(() -> newsSourceRepository.save(NewsSource.builder()
                            .sourceName(sourceName)
                            .rssFeedUrl(feedUrl)
                            .language(language)
                            .build()));

            int savedCount = 0;

            for (SyndEntry entry : feed.getEntries()) {
                Optional<Article> existingArticle = articleRepository.findByContentUrl(entry.getLink());

                if (existingArticle.isEmpty()) {

                    String rawContent = "";

                    if (entry.getDescription() != null && entry.getDescription().getValue() != null) {
                        rawContent = entry.getDescription().getValue();
                    }

                    if (rawContent.isEmpty() && entry.getContents() != null && !entry.getContents().isEmpty()) {
                        rawContent = entry.getContents().get(0).getValue();
                    }

                    String cleanContent = rawContent.replaceAll("<[^>]*>", "").trim();

                    if (cleanContent.isEmpty() || cleanContent.length() < 15) {
                        continue;
                    }

                    Article newArticle = Article.builder()
                            .title(entry.getTitle())
                            .originalContent(cleanContent)
                            .contentUrl(entry.getLink())
                            .source(source)
                            .category(category)
                            .edition(edition) // Has an edition, so it will stay for 30 days
                            .publishedAt(entry.getPublishedDate() != null ?
                                    entry.getPublishedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime() :
                                    java.time.LocalDateTime.now())
                            .build();

                    articleRepository.save(newArticle);
                    savedCount++;
                }
            }
            log.info("Successfully saved {} NEW articles for {} ({})", savedCount, sourceName, categoryName);

        } catch (Exception e) {
            log.error("Failed to fetch RSS feed from {}: {}", sourceName, e.getMessage());
        }
    }
}