package org.example.readingtracker.dto;

import lombok.*;
import org.example.readingtracker.model.ReadingStatus;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserBookUpdateRequest {
    private ReadingStatus status;
    private Integer pagesRead;
    private Integer rating;
    private String notes;
    private LocalDate startedAt;
    private LocalDate finishedAt;
}