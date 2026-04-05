package org.example.readingtracker.repository;

import org.example.readingtracker.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByStorygraphId(String storygraphId);
    boolean existsByStorygraphId(String storygraphId);
}