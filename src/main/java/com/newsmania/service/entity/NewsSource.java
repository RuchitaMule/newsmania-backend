package com.newsmania.service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "news_sources")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsSource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer sourceId;

    @Column(nullable = false, length = 150)
    private String sourceName;

    @Column(length = 255)
    private String baseUrl;

    @Column(nullable = false, length = 255, unique = true)
    private String rssFeedUrl;

    @Column(length = 50)
    private String country;

    @Column(length = 30)
    private String language;
}