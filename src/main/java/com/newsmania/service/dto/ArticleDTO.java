package com.newsmania.service.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ArticleDTO {
    private String id; // Changed to String because UUIDs look like "123e4567-e89b-12d3..."
    private String title;
    private String originalContent;
    private String sourceName;
    private String region;
    private String category; // <-- ADD THIS
    private String aiSummary;
    private String sentiment;
    private String examRelevance;
    private String keyVocabulary;
}