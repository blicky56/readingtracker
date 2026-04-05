package org.example.readingtracker.mapper;

import org.example.readingtracker.dto.BookDto;
import org.example.readingtracker.dto.SearchResultDto;
import org.example.readingtracker.model.Book;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class BookMapper {

    public BookDto toDto(Book book) {
        return BookDto.builder()
                .id(book.getId())
                .storygraphId(book.getStorygraphId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .coverUrl(book.getCoverUrl())
                .totalPages(book.getTotalPages())
                .description(book.getDescription())
                .genres(parseGenres(book.getGenres()))
                .publicationYear(book.getPublicationYear())
                .build();
    }

    public Book fromSearchResult(SearchResultDto dto) {
        return Book.builder()
                .storygraphId(dto.getStorygraphId())
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .coverUrl(dto.getCoverUrl())
                .totalPages(dto.getTotalPages())
                .publicationYear(dto.getPublicationYear())
                .genres(joinGenres(dto.getGenres()))
                .cachedAt(LocalDateTime.now())
                .build();
    }

    public BookDto fromSearchResultToDto(SearchResultDto dto) {
        return BookDto.builder()
                .storygraphId(dto.getStorygraphId())
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .coverUrl(dto.getCoverUrl())
                .totalPages(dto.getTotalPages())
                .publicationYear(dto.getPublicationYear())
                .genres(dto.getGenres())
                .build();
    }

    private List<String> parseGenres(String genres) {
        if (genres == null || genres.isBlank()) return Collections.emptyList();
        return Arrays.stream(genres.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private String joinGenres(List<String> genres) {
        if (genres == null || genres.isEmpty()) return "";
        return String.join(",", genres);
    }
}