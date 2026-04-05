package org.example.readingtracker.mapper;

import lombok.RequiredArgsConstructor;
import org.example.readingtracker.dto.UserBookDto;
import org.example.readingtracker.dto.UserBookUpdateRequest;
import org.example.readingtracker.model.ReadingStatus;
import org.example.readingtracker.model.UserBook;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserBookMapper {

    private final BookMapper bookMapper;

    public UserBookDto toDto(UserBook userBook) {
        return UserBookDto.builder()
                .id(userBook.getId())
                .book(bookMapper.toDto(userBook.getBook()))
                .status(userBook.getStatus())
                .pagesRead(userBook.getPagesRead())
                .rating(userBook.getRating())
                .notes(userBook.getNotes())
                .startedAt(userBook.getStartedAt())
                .finishedAt(userBook.getFinishedAt())
                .addedAt(userBook.getAddedAt())
                .updatedAt(userBook.getUpdatedAt())
                .progressPercent(calculateProgress(userBook))
                .build();
    }

    public void applyUpdate(UserBook userBook, UserBookUpdateRequest request) {
        if (request.getStatus() != null) {
            userBook.setStatus(request.getStatus());
        }
        if (request.getPagesRead() != null) {
            userBook.setPagesRead(request.getPagesRead());
        }
        if (request.getRating() != null) {
            userBook.setRating(request.getRating());
        }
        if (request.getNotes() != null) {
            userBook.setNotes(request.getNotes());
        }
        if (request.getStartedAt() != null) {
            userBook.setStartedAt(request.getStartedAt());
        }
        if (request.getFinishedAt() != null) {
            userBook.setFinishedAt(request.getFinishedAt());
        }
        if (ReadingStatus.READ.equals(request.getStatus()) && userBook.getBook().getTotalPages() != null) {
            userBook.setPagesRead(userBook.getBook().getTotalPages());
        }
    }

    private Integer calculateProgress(UserBook userBook) {
        Integer total = userBook.getBook().getTotalPages();
        Integer read = userBook.getPagesRead();
        if (total == null || total == 0 || read == null) return 0;
        return Math.min(100, (int) Math.round((read * 100.0) / total));
    }
}