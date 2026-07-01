
package com.newsmania.service.controller;

import com.newsmania.service.dto.ArticleDTO;
import com.newsmania.service.entity.Article;
import com.newsmania.service.repository.ArticleRepository;
import com.newsmania.service.service.ArticleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.newsmania.service.service.PdfGenerationService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/articles")
@RequiredArgsConstructor

@Slf4j
public class ArticleController {

    private final ArticleService articleService;
    private final PdfGenerationService pdfGenerationService;
    private final ArticleRepository articleRepository;

    @GetMapping
    public ResponseEntity<List<ArticleDTO>> getAllArticles() {
        return ResponseEntity.ok(articleService.getAllArticles());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ArticleDTO>> getArticlesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(articleService.getArticlesByCategory(category));
    }

    @GetMapping("/source/{sourceName}")
    public ResponseEntity<List<ArticleDTO>> getArticlesBySource(@PathVariable String sourceName) {
        return ResponseEntity.ok(articleService.getArticlesBySource(sourceName));
    }

    // --- NEW: Extremely clean endpoint delegating to the Service ---
    @GetMapping("/{id}/generate-summary")
    public ResponseEntity<ArticleDTO> generateSummaryOnDemand(@PathVariable UUID id) {
        try {
            ArticleDTO updatedArticle = articleService.generateAndSaveSummary(id);
            return ResponseEntity.ok(updatedArticle);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/by-date")
    public ResponseEntity<List<Article>> getArticlesByDate(@RequestParam("date") String dateString) {
        try {
            // Parse the incoming date string (Expected format: YYYY-MM-DD)
            LocalDate localDate = LocalDate.parse(dateString);

            // Get the absolute start and end of that specific day
            LocalDateTime startOfDay = localDate.atStartOfDay(); // 00:00:00
            LocalDateTime endOfDay = localDate.atTime(LocalTime.MAX); // 23:59:59.999999999

            List<Article> articles = articleRepository.findByPublishedAtBetweenOrderByPublishedAtDesc(startOfDay, endOfDay);

            return ResponseEntity.ok(articles);
        } catch (Exception e) {
            log.error("Invalid date format requested: {}", dateString);
            return ResponseEntity.badRequest().build();
        }
    }

    // --- NEW: Search & Archive Endpoint ---
    @GetMapping("/search")
    public ResponseEntity<List<ArticleDTO>> searchAndArchiveArticles(
            @RequestParam(value = "q", required = false) String query,
            @RequestParam(value = "date", required = false) String date) {

        try {
            List<ArticleDTO> results = articleService.searchArticles(query, date);
            return ResponseEntity.ok(results);
        } catch (IllegalArgumentException e) {
            log.error("Search Error: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // --- NEW: Download PDF Endpoint ---
    @GetMapping("/daily-pdf")
    public ResponseEntity<byte[]> downloadDailyPdf() {
        byte[] pdfBytes = pdfGenerationService.generateDailyCurrentAffairsPdf();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        // This tells the browser to download the file instead of just showing code
        headers.setContentDispositionFormData("attachment", "Newsmania_Current_Affairs.pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}