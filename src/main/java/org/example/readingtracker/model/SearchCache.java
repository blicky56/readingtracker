package org.example.readingtracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "search_cache")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "search_term", nullable = false)
    private String searchTerm;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String resultJson;

    @Column(name = "cached_at", nullable = false)
    private LocalDateTime cachedAt;
}