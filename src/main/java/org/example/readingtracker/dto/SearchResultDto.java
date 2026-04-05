package org.example.readingtracker.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchResultDto {
    private String storygraphId;
    private String title;
    private String author;
    private String coverUrl;
    private Integer totalPages;
    private Integer publicationYear;
    private List<String> genres;
}