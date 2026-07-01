// File: service/repository/BookmarkRepository.java
package com.newsmania.service.repository;

import com.newsmania.service.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, UUID> {

    // Get all bookmarks for the logged-in user, newest first
    List<Bookmark> findByUser_EmailOrderBySavedAtDesc(String email);

    // Find a specific bookmark to delete it
    Optional<Bookmark> findByUser_EmailAndArticle_ArticleId(String email, UUID articleId);

    // Check if an article is already bookmarked (for the UI toggle)
    boolean existsByUser_EmailAndArticle_ArticleId(String email, UUID articleId);
}