// File: service/service/BookmarkService.java
package com.newsmania.service.service;

import com.newsmania.service.dto.ArticleDTO;
import com.newsmania.service.entity.Article;
import com.newsmania.service.entity.Bookmark;
import com.newsmania.service.entity.User;
import com.newsmania.service.repository.ArticleRepository;
import com.newsmania.service.repository.BookmarkRepository;
import com.newsmania.service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final ArticleService articleService; // Reusing this to convert Articles to DTOs

    // --- SECURE HELPER METHOD ---
    private String getAuthenticatedUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @Transactional
    public String toggleBookmark(UUID articleId) {
        String email = getAuthenticatedUserEmail();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        // If it exists, remove it (Toggle OFF)
        if (bookmarkRepository.existsByUser_EmailAndArticle_ArticleId(email, articleId)) {
            Bookmark bookmark = bookmarkRepository.findByUser_EmailAndArticle_ArticleId(email, articleId).get();
            bookmarkRepository.delete(bookmark);
            return "Bookmark removed";
        }

        // If it doesn't exist, create it (Toggle ON)
        Bookmark newBookmark = Bookmark.builder()
                .user(user)
                .article(article)
                .build();
        bookmarkRepository.save(newBookmark);
        return "Bookmark saved";
    }

    @Transactional(readOnly = true)
    public boolean isBookmarked(UUID articleId) {
        String email = getAuthenticatedUserEmail();
        return bookmarkRepository.existsByUser_EmailAndArticle_ArticleId(email, articleId);
    }

    @Transactional(readOnly = true)
    public List<ArticleDTO> getUserBookmarks() {
        String email = getAuthenticatedUserEmail();

        // Fetch the user's bookmarks, extract the Article, and reuse your DTO converter!
        return bookmarkRepository.findByUser_EmailOrderBySavedAtDesc(email).stream()
                .map(Bookmark::getArticle)
                // We use the existing logic from ArticleService to fetch metadata/summaries
                .map(article -> articleService.convertToDTO(article, article.getMetadata()))
                .collect(Collectors.toList());
    }
}