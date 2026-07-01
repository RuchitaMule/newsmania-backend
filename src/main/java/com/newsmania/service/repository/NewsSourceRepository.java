package com.newsmania.service.repository;

import com.newsmania.service.entity.NewsSource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NewsSourceRepository extends JpaRepository<NewsSource, Integer> {
    Optional<NewsSource> findBySourceName(String sourceName);
    Optional<NewsSource> findByRssFeedUrl(String rssFeedUrl);
}