// File: service/entity/TranslatedArticle.java
package com.newsmania.service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
// The unique constraint ensures we never accidentally translate and save the exact same article in the exact same language twice!
@Table(name = "translated_articles", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"article_id", "language_code"})
})
public class TranslatedArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Links back to your main Article table
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    // Stores the language, e.g., "mr" (Marathi), "hi" (Hindi), "gu" (Gujarati)
    @Column(name = "language_code", nullable = false, length = 10)
    private String languageCode;

    @Column(columnDefinition = "TEXT")
    private String translatedTitle;

    @Column(columnDefinition = "TEXT")
    private String translatedContent;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime translatedAt;
}