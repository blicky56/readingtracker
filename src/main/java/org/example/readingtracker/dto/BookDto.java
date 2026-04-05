package org.example.readingtracker.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDto {
    private Long id;
    private String storygraphId;
    private String title;
    private String author;
    private String coverUrl;
    private Integer totalPages;
    private String description;
    private List<String> genres;
    private Integer publicationYear;
    private boolean inLibrary;
}