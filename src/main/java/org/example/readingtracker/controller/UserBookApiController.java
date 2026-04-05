package org.example.readingtracker.controller;

import lombok.RequiredArgsConstructor;
import org.example.readingtracker.dto.UserBookDto;
import org.example.readingtracker.dto.UserBookUpdateRequest;
import org.example.readingtracker.model.ReadingStatus;
import org.example.readingtracker.service.UserBookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/library")
public class UserBookApiController {

    private final UserBookService userBookService;

    @GetMapping
    public ResponseEntity<List<UserBookDto>> getAll(
            @RequestParam(required = false) ReadingStatus status) {
        List<UserBookDto> result = status != null
                ? userBookService.getByStatus(status)
                : userBookService.getAll();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserBookDto> getById(@PathVariable Long id) {
        return userBookService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<UserBookDto> add(@RequestParam Long bookId,
                                           @RequestParam ReadingStatus status) {
        UserBookDto created = userBookService.addToLibrary(bookId, status);
        return ResponseEntity.ok(created);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserBookDto> update(@PathVariable Long id,
                                              @RequestBody UserBookUpdateRequest request) {
        UserBookDto updated = userBookService.update(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userBookService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<UserBookService.LibraryStats> getStats() {
        return ResponseEntity.ok(userBookService.getStats());
    }
}