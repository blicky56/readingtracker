package org.example.readingtracker.controller;

import lombok.RequiredArgsConstructor;
import org.example.readingtracker.dto.BookDto;
import org.example.readingtracker.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
public class BookApiController {

    private final BookService bookService;

    @GetMapping("/search")
    public ResponseEntity<List<BookDto>> search(@RequestParam String q) {
        if (q.isBlank()) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(bookService.search(q));
    }

    @GetMapping("/{storygraphId}")
    public ResponseEntity<BookDto> getBook(@PathVariable String storygraphId) {
        return bookService.findByStorygraphId(storygraphId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    BookDto fetched = bookService.getOrFetchBook(storygraphId);
                    return fetched != null ? ResponseEntity.ok(fetched) : ResponseEntity.notFound().build();
                });
    }
}