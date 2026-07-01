// File: service/controller/BookmarkController.java
package com.newsmania.service.controller;

import com.newsmania.service.dto.ArticleDTO;
import com.newsmania.service.service.BookmarkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    // 1. Get all bookmarks for the logged-in user
    @GetMapping
    public ResponseEntity<List<ArticleDTO>> getMyBookmarks() {
        return ResponseEntity.ok(bookmarkService.getUserBookmarks());
    }

    // 2. Toggle a bookmark (Add/Remove)
    @PostMapping("/{articleId}")
    public ResponseEntity<Map<String, String>> toggleBookmark(@PathVariable UUID articleId) {
        String result = bookmarkService.toggleBookmark(articleId);
        return ResponseEntity.ok(Map.of("message", result));
    }

    // 3. Check if a specific article is bookmarked (to color the icon correctly in the UI)
    @GetMapping("/{articleId}/status")
    public ResponseEntity<Map<String, Boolean>> checkBookmarkStatus(@PathVariable UUID articleId) {
        boolean isBookmarked = bookmarkService.isBookmarked(articleId);
        return ResponseEntity.ok(Map.of("isBookmarked", isBookmarked));
    }
}