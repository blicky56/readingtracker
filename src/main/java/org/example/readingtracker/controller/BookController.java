package org.example.readingtracker.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.readingtracker.dto.BookDto;
import org.example.readingtracker.model.ReadingStatus;
import org.example.readingtracker.service.BookService;
import org.example.readingtracker.service.UserBookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final UserBookService userBookService;

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String q, Model model) {
        if (q != null && !q.isBlank()) {
            List<BookDto> results = bookService.search(q);

            results.forEach(b -> log.debug("Result: [{}] {}", b.getStorygraphId(), b.getTitle()));

            model.addAttribute("results", results);
            model.addAttribute("query", q);
        }
        return "search";
    }

    @GetMapping("/{storygraphId}")
    public String bookDetail(@PathVariable String storygraphId, Model model) {
        BookDto book = bookService.getOrFetchBook(storygraphId);
        if (book == null) return "redirect:/books/search";

        boolean inLibrary = false;
        if (book.getId() != null) {
            inLibrary = userBookService.isInLibrary(book.getId());
        }

        model.addAttribute("book", book);
        model.addAttribute("inLibrary", inLibrary);
        model.addAttribute("statuses", ReadingStatus.values());
        return "book-detail";
    }

    @PostMapping("/{storygraphId}/add")
    public String addToLibrary(@PathVariable String storygraphId,
                               @RequestParam ReadingStatus status) {
        BookDto book = bookService.saveBookFromSearch(storygraphId);
        if (book != null && book.getId() != null) {
            userBookService.addToLibrary(book.getId(), status);
        }
        return "redirect:/library";
    }
}