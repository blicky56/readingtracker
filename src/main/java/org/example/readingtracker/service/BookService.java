package org.example.readingtracker.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.readingtracker.dto.BookDto;
import org.example.readingtracker.dto.SearchResultDto;
import org.example.readingtracker.mapper.BookMapper;
import org.example.readingtracker.model.Book;
import org.example.readingtracker.model.SearchCache;
import org.example.readingtracker.repository.BookRepository;
import org.example.readingtracker.repository.SearchCacheRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private static final int CACHE_TTL_HOURS = 6;

    private final BookRepository bookRepository;
    private final SearchCacheRepository searchCacheRepository;
    private final StoryGraphParser parser;
    private final BookMapper bookMapper;
    private final ObjectMapper objectMapper;

    public List<BookDto> search(String term) {
        if (term == null || term.isBlank()) return Collections.emptyList();

        String normalizedTerm = term.trim().toLowerCase();

        Optional<SearchCache> cached = searchCacheRepository.findBySearchTerm(normalizedTerm);
        if (cached.isPresent() && isCacheValid(cached.get())) {
            log.debug("Cache hit for term '{}'", normalizedTerm);
            return deserializeResults(cached.get().getResultJson());
        }

        List<SearchResultDto> parsed = parser.search(term.trim());
        if (parsed.isEmpty()) return Collections.emptyList();

        List<BookDto> dtos = parsed.stream()
                .map(bookMapper::fromSearchResultToDto)
                .toList();

        saveCache(normalizedTerm, dtos);
        return dtos;
    }


    @Transactional
    public BookDto getOrFetchBook(String storygraphId) {
        Optional<Book> existing = bookRepository.findByStorygraphId(storygraphId);
        if (existing.isPresent()) {
            return bookMapper.toDto(existing.get());
        }

        String description = parser.fetchDescription(storygraphId);

        SearchResultDto meta = findInCache(storygraphId);

        if (meta == null) {
            log.warn("No metadata found for storygraphId '{}', returning stub", storygraphId);
            return BookDto.builder()
                    .storygraphId(storygraphId)
                    .title("Unknown")
                    .description(description)
                    .build();
        }

        Book book = bookMapper.fromSearchResult(meta);
        book.setDescription(description);
        Book saved = bookRepository.save(book);
        return bookMapper.toDto(saved);
    }

    @Transactional
    public BookDto saveBookFromSearch(String storygraphId) {

        Optional<Book> existing = bookRepository.findByStorygraphId(storygraphId);
        if (existing.isPresent()) return bookMapper.toDto(existing.get());

        SearchResultDto meta = findInCache(storygraphId);
        if (meta == null) {
            log.error("Cannot save book '{}': metadata not found in cache", storygraphId);
            return null;
        }

        String description = parser.fetchDescription(storygraphId);

        Book book = bookMapper.fromSearchResult(meta);
        book.setDescription(description);
        Book saved = bookRepository.save(book);
        return bookMapper.toDto(saved);
    }

    public Optional<BookDto> findById(Long id) {
        return bookRepository.findById(id).map(bookMapper::toDto);
    }

    public Optional<BookDto> findByStorygraphId(String storygraphId) {
        return bookRepository.findByStorygraphId(storygraphId).map(bookMapper::toDto);
    }

    private SearchResultDto findInCache(String storygraphId) {
        return searchCacheRepository.findAll().stream()
                .flatMap(cache -> {
                    List<BookDto> dtos = deserializeResults(cache.getResultJson());
                    return dtos.stream();
                })
                .filter(dto -> storygraphId.equals(dto.getStorygraphId()))
                .findFirst()
                .map(dto -> SearchResultDto.builder()
                        .storygraphId(dto.getStorygraphId())
                        .title(dto.getTitle())
                        .author(dto.getAuthor())
                        .coverUrl(dto.getCoverUrl())
                        .totalPages(dto.getTotalPages())
                        .publicationYear(dto.getPublicationYear())
                        .genres(dto.getGenres())
                        .build())
                .orElse(null);
    }

    private boolean isCacheValid(SearchCache cache) {
        return cache.getCachedAt().isAfter(LocalDateTime.now().minusHours(CACHE_TTL_HOURS));
    }

    private void saveCache(String term, List<BookDto> dtos) {
        try {
            String json = objectMapper.writeValueAsString(dtos);
            SearchCache entry = searchCacheRepository.findBySearchTerm(term)
                    .orElse(SearchCache.builder().searchTerm(term).build());
            entry.setResultJson(json);
            entry.setCachedAt(LocalDateTime.now());
            searchCacheRepository.save(entry);
        } catch (Exception e) {
            log.warn("Failed to save search cache: {}", e.getMessage());
        }
    }

    private List<BookDto> deserializeResults(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("Failed to deserialize search cache: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}