//
//package com.newsmania.service.service;
//
//import com.newsmania.service.dto.ArticleDTO;
//import com.newsmania.service.entity.Article;
//import com.newsmania.service.entity.ArticleMetadata;
//import com.newsmania.service.entity.User;
//import com.newsmania.service.repository.ArticleMetadataRepository;
//import com.newsmania.service.repository.ArticleRepository;
//import com.newsmania.service.repository.UserRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Transactional(readOnly = true)
//public class ArticleService {
//
//    private final ArticleRepository articleRepository;
//    private final ArticleMetadataRepository metadataRepository;
//    private final AiService aiService; // <-- Inject AiService here
//    private final UserRepository userRepository; // Inject this to check user preferences!
//
//    // --- THE HARD-CODED FIREWALL (Add more words as needed) ---
//    private static final List<String> BLOCKED_KEYWORDS = Arrays.asList(
//            "murder", "kill", "death", "dead", "rape", "terror", "attack",
//            "bomb", "suicide", "assassinate", "blood", "violence", "gunman"
//    );
//
//    public List<ArticleDTO> getAllArticles() {
//        return articleRepository.findAll().stream()
//                .map(this::convertToDTOWithMetadataLookup)
//                .collect(Collectors.toList());
//    }
//
//
//    // --- SECURE HELPER: Check if the current user has Kids Mode ON ---
//    private boolean isKidsModeActiveForCurrentUser() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        // If the user isn't logged in, or the auth is anonymous, default to FALSE
//        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
//            return false;
//        }
//
//        return userRepository.findByEmail(auth.getName())
//                .map(User::isKidsModeActive)
//                .orElse(false);
//    }
//
//    // --- THE DUAL-LAYER FILTER ---
//    private boolean isArticleSafeForKids(Article article) {
//        // LAYER 1: The AI Filter. Reject if Gemini already flagged it as NEGATIVE.
//        if ("NEGATIVE".equalsIgnoreCase(article.getSentiment())) {
//            return false;
//        }
//
//        // LAYER 2: The Regex/Keyword Firewall.
//        // Check title and content for restricted words (ignoring case)
//        String titleLower = article.getTitle() != null ? article.getTitle().toLowerCase() : "";
//        String contentLower = article.getOriginalContent() != null ? article.getOriginalContent().toLowerCase() : "";
//
//        for (String word : BLOCKED_KEYWORDS) {
//            // Using regex \b to match exact whole words (so "skill" doesn't get blocked by "kill")
//            if (titleLower.matches(".*\\b" + word + "\\b.*") ||
//                    contentLower.matches(".*\\b" + word + "\\b.*")) {
//                return false;
//            }
//        }
//
//        return true; // Passed both layers! It's safe.
//    }
//
//    public List<ArticleDTO> getArticlesByCategory(String categoryName) {
//        return articleRepository.findByCategory_CategoryNameOrderByPublishedAtDesc(categoryName).stream()
//                .map(this::convertToDTOWithMetadataLookup)
//                .collect(Collectors.toList());
//    }
//
//    public List<ArticleDTO> getArticlesBySource(String sourceName) {
//        return articleRepository.findBySource_SourceNameOrderByPublishedAtDesc(sourceName).stream()
//                .map(this::convertToDTOWithMetadataLookup)
//                .collect(Collectors.toList());
//    }
//
//    // --- NEW: Safe Transactional Method for Gemini ---
//    @Transactional // This keeps the DB session open during the entire process
//    public ArticleDTO generateAndSaveSummary(UUID articleId) {
//        Article article = articleRepository.findById(articleId)
//                .orElseThrow(() -> new RuntimeException("Article not found"));
//
//        Optional<ArticleMetadata> existingMetadata = metadataRepository.findByArticle_ArticleId(articleId);
//
//        // 1. If we already generated it previously, just return it!
//        if (existingMetadata.isPresent() && existingMetadata.get().getAiSummary() != null) {
//            return convertToDTO(article, existingMetadata.get());
//        }
//
//        // 2. Otherwise, call Gemini
//        Map<String, String> aiData = aiService.generateSummaryAndSentiment(article.getOriginalContent());
//
//        // 3. Save the new metadata
//        ArticleMetadata newMetadata = ArticleMetadata.builder()
//                .article(article)
//                .aiSummary(aiData.get("summary"))
//                .sentiment(aiData.get("sentiment"))
//                .examRelevance(aiData.get("examRelevance")) // <-- ADD THIS
//                .keyVocabulary(aiData.get("keyVocabulary")) // <-- ADD THIS
//                .build();
//        metadataRepository.save(newMetadata);
//
//        // 4. Safely convert to DTO while the session is still active!
//        return convertToDTO(article, newMetadata);
//    }
//
//    private ArticleDTO convertToDTOWithMetadataLookup(Article article) {
//        Optional<ArticleMetadata> meta = metadataRepository.findByArticle_ArticleId(article.getArticleId());
//        return convertToDTO(article, meta.orElse(null));
//    }
//
//    public ArticleDTO convertToDTO(Article article, ArticleMetadata metadata) {
//        return ArticleDTO.builder()
//                .id(article.getArticleId().toString())
//                .title(article.getTitle())
//                .originalContent(article.getOriginalContent())
//                .sourceName(article.getSource() != null ? article.getSource().getSourceName() : "Unknown")
//                .region(article.getEdition() != null ? article.getEdition().getEditionName() : "Global")
//                .category(article.getCategory() != null ? article.getCategory().getCategoryName() : "General")
//                .aiSummary(metadata != null ? metadata.getAiSummary() : "Summary not available.")
//                .sentiment(metadata != null ? metadata.getSentiment() : "NEUTRAL")
//                .examRelevance(metadata != null && metadata.getExamRelevance() != null ? metadata.getExamRelevance() : "General Knowledge")
//                .keyVocabulary(metadata != null && metadata.getKeyVocabulary() != null ? metadata.getKeyVocabulary() : "Generate summary to view vocabulary.")
//
//                .build();
//    }
//}



package com.newsmania.service.service;

import com.newsmania.service.dto.ArticleDTO;
import com.newsmania.service.entity.Article;
import com.newsmania.service.entity.ArticleMetadata;
import com.newsmania.service.entity.User;
import com.newsmania.service.repository.ArticleMetadataRepository;
import com.newsmania.service.repository.ArticleRepository;
import com.newsmania.service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleMetadataRepository metadataRepository;
    private final AiService aiService;
    private final UserRepository userRepository;

    // --- THE HARD-CODED FIREWALL (Add more words as needed) ---
    private static final List<String> BLOCKED_KEYWORDS = Arrays.asList(
            
            "murder", "kill", "death", "dead", "rape", "terror", "attack",
            "bomb", "suicide", "assassinate", "blood", "violence", "gunman",
            "illegal", "crime", "criminal", "arrest", "smuggle", "drug"

    );

    // --- SECURE HELPER: Check if the current user has Kids Mode ON ---
    private boolean isKidsModeActiveForCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            return false;
        }

        return userRepository.findByEmail(auth.getName())
                .map(User::isKidsModeActive)
                .orElse(false);
    }

    // --- THE DUAL-LAYER FILTER (Now uses ArticleDTO!) ---
    private boolean isArticleSafeForKids(ArticleDTO articleDTO) {
        // LAYER 1: The AI Filter. Reject if Gemini already flagged it as NEGATIVE.
        if ("NEGATIVE".equalsIgnoreCase(articleDTO.getSentiment())) {
            return false;
        }

        // LAYER 2: The Regex/Keyword Firewall.
        String titleLower = articleDTO.getTitle() != null ? articleDTO.getTitle().toLowerCase() : "";
        String contentLower = articleDTO.getOriginalContent() != null ? articleDTO.getOriginalContent().toLowerCase() : "";

        for (String word : BLOCKED_KEYWORDS) {
            if (titleLower.matches(".*\\b" + word + "\\b.*") ||
                    contentLower.matches(".*\\b" + word + "\\b.*")) {
                return false;
            }
        }

        return true;
    }

    // Helper method to apply the filter to any list of DTOs
    private List<ArticleDTO> applyKidsModeFilter(List<ArticleDTO> articles) {
        if (!isKidsModeActiveForCurrentUser()) {
            return articles; // If Kids mode is off, return all articles
        }
        return articles.stream()
                .filter(this::isArticleSafeForKids)
                .collect(Collectors.toList());
    }

    // --- UPDATED FETCH METHODS ---

    public List<ArticleDTO> getAllArticles() {
        List<ArticleDTO> rawArticles = articleRepository.findAll().stream()
                .map(this::convertToDTOWithMetadataLookup)
                .collect(Collectors.toList());
        return applyKidsModeFilter(rawArticles);
    }

    public List<ArticleDTO> getArticlesByCategory(String categoryName) {
        List<ArticleDTO> rawArticles = articleRepository.findByCategory_CategoryNameOrderByPublishedAtDesc(categoryName).stream()
                .map(this::convertToDTOWithMetadataLookup)
                .collect(Collectors.toList());
        return applyKidsModeFilter(rawArticles);
    }

    public List<ArticleDTO> getArticlesBySource(String sourceName) {
        List<ArticleDTO> rawArticles = articleRepository.findBySource_SourceNameOrderByPublishedAtDesc(sourceName).stream()
                .map(this::convertToDTOWithMetadataLookup)
                .collect(Collectors.toList());
        return applyKidsModeFilter(rawArticles);
    }

    // --- Safe Transactional Method for Gemini ---
    @Transactional
    public ArticleDTO generateAndSaveSummary(UUID articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        Optional<ArticleMetadata> existingMetadata = metadataRepository.findByArticle_ArticleId(articleId);

        if (existingMetadata.isPresent() && existingMetadata.get().getAiSummary() != null) {
            return convertToDTO(article, existingMetadata.get());
        }

        Map<String, String> aiData = aiService.generateSummaryAndSentiment(article.getOriginalContent());

        ArticleMetadata newMetadata = ArticleMetadata.builder()
                .article(article)
                .aiSummary(aiData.get("summary"))
                .sentiment(aiData.get("sentiment"))
                .examRelevance(aiData.get("examRelevance"))
                .keyVocabulary(aiData.get("keyVocabulary"))
                .build();
        metadataRepository.save(newMetadata);

        return convertToDTO(article, newMetadata);
    }

    private ArticleDTO convertToDTOWithMetadataLookup(Article article) {
        Optional<ArticleMetadata> meta = metadataRepository.findByArticle_ArticleId(article.getArticleId());
        return convertToDTO(article, meta.orElse(null));
    }

    public ArticleDTO convertToDTO(Article article, ArticleMetadata metadata) {
        return ArticleDTO.builder()
                .id(article.getArticleId().toString())
                .title(article.getTitle())
                .originalContent(article.getOriginalContent())
                .sourceName(article.getSource() != null ? article.getSource().getSourceName() : "Unknown")
                .region(article.getEdition() != null ? article.getEdition().getEditionName() : "Global")
                .category(article.getCategory() != null ? article.getCategory().getCategoryName() : "General")
                .aiSummary(metadata != null ? metadata.getAiSummary() : "Summary not available.")
                .sentiment(metadata != null ? metadata.getSentiment() : "NEUTRAL")
                .examRelevance(metadata != null && metadata.getExamRelevance() != null ? metadata.getExamRelevance() : "General Knowledge")
                .keyVocabulary(metadata != null && metadata.getKeyVocabulary() != null ? metadata.getKeyVocabulary() : "Generate summary to view vocabulary.")
                .build();
    }

    // --- NEW: Smart Search & Date Archive ---
    public List<ArticleDTO> searchArticles(String keyword, String dateString) {
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;

        // If a date is provided, calculate the exact start and end milliseconds of that day
        if (dateString != null && !dateString.isEmpty()) {
            try {
                LocalDate localDate = LocalDate.parse(dateString);
                startDate = localDate.atStartOfDay();
                endDate = localDate.atTime(java.time.LocalTime.MAX);
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid date format. Expected YYYY-MM-DD");
            }
        }

        // If keyword is empty, set to null so the JPQL query ignores it
        String finalKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

        // Fetch from DB
        List<ArticleDTO> rawArticles = articleRepository.searchArticles(finalKeyword, startDate, endDate).stream()
                .map(this::convertToDTOWithMetadataLookup)
                .collect(Collectors.toList());

        // CRITICAL: Apply the security firewall before returning to the frontend!
        return applyKidsModeFilter(rawArticles);
    }
}