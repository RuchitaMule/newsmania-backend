package com.newsmania.service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "article_metadata")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleMetadata {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID metadataId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;

    @Column(columnDefinition = "TEXT")
    private String aiSummary;

    @Column(columnDefinition = "TEXT")
    private String timelineContext; // Background context of the event

    @Column(length = 50)
    private String sentiment; // Kept this from your MVP as it's useful!

    // --- NEW EDUCATIONAL FIELDS ---
    @Column(length = 100)
    private String examRelevance; // e.g., "UPSC / MPSC / Banking"

    @Column(columnDefinition = "TEXT")
    private String keyVocabulary; // e.g., "1. Ubiquitous: Found everywhere."
    // ------------------------------

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime generatedAt;
}