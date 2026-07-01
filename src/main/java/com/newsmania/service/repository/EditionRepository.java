package com.newsmania.service.repository;

import com.newsmania.service.entity.Edition;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EditionRepository extends JpaRepository<Edition, Integer> {
    Optional<Edition> findByEditionName(String editionName);
}