package org.example.readingtracker.repository;

import org.example.readingtracker.model.SearchCache;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface SearchCacheRepository extends JpaRepository<SearchCache, Long> {
    Optional<SearchCache> findBySearchTerm(String searchTerm);
    void deleteBySearchTerm(String searchTerm);
    void deleteByCachedAtBefore(LocalDateTime threshold);
}