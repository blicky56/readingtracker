package org.example.readingtracker.dto;

import lombok.*;
import org.example.readingtracker.model.ReadingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserBookDto {
    private Long id;
    private BookDto book;
    private ReadingStatus status;
    private Integer pagesRead;
    private Integer rating;
    private String notes;
    private LocalDate startedAt;
    private LocalDate finishedAt;
    private LocalDateTime addedAt;
    private LocalDateTime updatedAt;
    private Integer progressPercent;
}