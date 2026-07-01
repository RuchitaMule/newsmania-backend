// File: service/repository/TranslatedArticleRepository.java
package com.newsmania.service.repository;

import com.newsmania.service.entity.TranslatedArticle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TranslatedArticleRepository extends JpaRepository<TranslatedArticle, UUID> {

    // This is the magic method! It checks if a specific article is already translated into a specific language.
    Optional<TranslatedArticle> findByArticle_ArticleIdAndLanguageCode(UUID articleId, String languageCode);
}