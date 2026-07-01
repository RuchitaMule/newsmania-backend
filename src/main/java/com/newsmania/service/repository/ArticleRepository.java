
package com.newsmania.service.repository;

import com.newsmania.service.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArticleRepository extends JpaRepository<Article, UUID> {

    @Transactional
    void deleteByPublishedAtBefore(LocalDateTime cutoffDate);

    // Look inside the linked Category table for the name
    List<Article> findByCategory_CategoryNameOrderByPublishedAtDesc(String categoryName);

    // Look inside the linked Edition table for the name
    List<Article> findByEdition_EditionNameOrderByPublishedAtDesc(String editionName);

    // Look inside the linked Source table for the name
    List<Article> findBySource_SourceNameOrderByPublishedAtDesc(String sourceName);

    // Fetch articles for a specific day, sorted by newest first
    List<Article> findByPublishedAtBetweenOrderByPublishedAtDesc(LocalDateTime startOfDay, LocalDateTime endOfDay);

    Optional<Article> findByContentUrl(String contentUrl);



    // Find articles that don't have metadata yet, limit to a small batch to prevent API rate limits
    @Query("SELECT a FROM Article a LEFT JOIN ArticleMetadata am ON a.articleId = am.article.articleId WHERE am.metadataId IS NULL ORDER BY a.publishedAt DESC")
    List<Article> findUntaggedArticles(org.springframework.data.domain.Pageable pageable);
            // NEW LINE: Using your exact repository method and asking for Page 0, Size 5
    //
//    List<Article> untaggedArticles = articleRepository.findUntaggedArticles(PageRequest.of(0, 5));

    // Fetch articles from the last 24 hours that have AI educational metadata
    @Query("SELECT a FROM Article a JOIN FETCH a.metadata m WHERE a.publishedAt >= :yesterday AND m.examRelevance IS NOT NULL ORDER BY a.publishedAt DESC")
    List<Article> findDailyEducationalNews(@org.springframework.data.repository.query.Param("yesterday") java.time.LocalDateTime yesterday);

    // Temporarily removed the 'yesterday' time restriction for testing
    @Query("SELECT a FROM Article a JOIN FETCH a.metadata m WHERE m.examRelevance IS NOT NULL ORDER BY a.publishedAt DESC")
    List<Article> findDailyEducationalNews();


    // 1. Delete Live Feed (No Edition) older than 5 days, EXCEPT Bookmarks
    @Modifying
    @Transactional
    @Query("DELETE FROM Article a WHERE a.edition IS NULL AND a.publishedAt < :cutoffDate AND a.articleId NOT IN (SELECT b.article.articleId FROM Bookmark b)")
    void cleanUpOldLiveFeeds(@Param("cutoffDate") LocalDateTime cutoffDate);

    // 2. Delete Newspaper Editions older than 30 days, EXCEPT Bookmarks
    @Modifying
    @Transactional
    @Query("DELETE FROM Article a WHERE a.edition IS NOT NULL AND a.publishedAt < :cutoffDate AND a.articleId NOT IN (SELECT b.article.articleId FROM Bookmark b)")
    void cleanUpOldEditions(@Param("cutoffDate") LocalDateTime cutoffDate);

    // --- NEW: Smart Search & Archive Query ---
    @Query("SELECT a FROM Article a WHERE " +
            "(:keyword IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.originalContent) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "AND (cast(:startDate as timestamp) IS NULL OR a.publishedAt >= :startDate) " +
            "AND (cast(:endDate as timestamp) IS NULL OR a.publishedAt <= :endDate) " +
            "ORDER BY a.publishedAt DESC")
    List<Article> searchArticles(@Param("keyword") String keyword,
                                 @Param("startDate") LocalDateTime startDate,
                                 @Param("endDate") LocalDateTime endDate);
}

