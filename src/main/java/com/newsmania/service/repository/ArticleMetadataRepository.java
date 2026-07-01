package com.newsmania.service.repository;

import com.newsmania.service.entity.ArticleMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ArticleMetadataRepository extends JpaRepository<ArticleMetadata, UUID> {
    Optional<ArticleMetadata> findByArticle_ArticleId(UUID articleId);
}