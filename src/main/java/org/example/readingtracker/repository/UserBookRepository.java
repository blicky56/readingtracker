package org.example.readingtracker.repository;

import org.example.readingtracker.model.ReadingStatus;
import org.example.readingtracker.model.UserBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserBookRepository extends JpaRepository<UserBook, Long> {
    List<UserBook> findAllByOrderByUpdatedAtDesc();
    List<UserBook> findByStatus(ReadingStatus status);
    Optional<UserBook> findByBookId(Long bookId);
    boolean existsByBookId(Long bookId);
}