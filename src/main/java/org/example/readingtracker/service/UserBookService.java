package org.example.readingtracker.service;

import lombok.RequiredArgsConstructor;
import org.example.readingtracker.dto.UserBookDto;
import org.example.readingtracker.dto.UserBookUpdateRequest;
import org.example.readingtracker.mapper.UserBookMapper;
import org.example.readingtracker.model.Book;
import org.example.readingtracker.model.ReadingStatus;
import org.example.readingtracker.model.UserBook;
import org.example.readingtracker.repository.BookRepository;
import org.example.readingtracker.repository.UserBookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserBookService {

    private final UserBookRepository userBookRepository;
    private final BookRepository bookRepository;
    private final UserBookMapper userBookMapper;

    public List<UserBookDto> getAll() {
        return userBookRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(userBookMapper::toDto)
                .toList();
    }

    public List<UserBookDto> getByStatus(ReadingStatus status) {
        return userBookRepository.findByStatus(status)
                .stream()
                .map(userBookMapper::toDto)
                .toList();
    }

    public Map<ReadingStatus, List<UserBookDto>> getAllGroupedByStatus() {
        return getAll().stream()
                .collect(Collectors.groupingBy(UserBookDto::getStatus));
    }

    public Optional<UserBookDto> getById(Long id) {
        return userBookRepository.findById(id).map(userBookMapper::toDto);
    }

    public Optional<UserBookDto> getByBookId(Long bookId) {
        return userBookRepository.findByBookId(bookId).map(userBookMapper::toDto);
    }

    public boolean isInLibrary(Long bookId) {
        return userBookRepository.existsByBookId(bookId);
    }

    @Transactional
    public UserBookDto addToLibrary(Long bookId, ReadingStatus status) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book not found: " + bookId));

        if (userBookRepository.existsByBookId(bookId)) {
            return userBookMapper.toDto(userBookRepository.findByBookId(bookId).get());
        }

        UserBook userBook = UserBook.builder()
                .book(book)
                .status(status)
                .pagesRead(0)
                .build();

        return userBookMapper.toDto(userBookRepository.save(userBook));
    }

    @Transactional
    public UserBookDto update(Long id, UserBookUpdateRequest request) {
        UserBook userBook = userBookRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("UserBook not found: " + id));

        userBookMapper.applyUpdate(userBook, request);
        return userBookMapper.toDto(userBookRepository.save(userBook));
    }

    @Transactional
    public void delete(Long id) {
        if (!userBookRepository.existsById(id)) {
            throw new NoSuchElementException("UserBook not found: " + id);
        }
        userBookRepository.deleteById(id);
    }

    public LibraryStats getStats() {
        List<UserBook> all = userBookRepository.findAll();
        long read = all.stream().filter(b -> b.getStatus() == ReadingStatus.READ).count();
        long reading = all.stream().filter(b -> b.getStatus() == ReadingStatus.CURRENTLY_READING).count();
        long toRead = all.stream().filter(b -> b.getStatus() == ReadingStatus.TO_READ).count();
        long dnf = all.stream().filter(b -> b.getStatus() == ReadingStatus.DID_NOT_FINISH).count();
        double avgRating = all.stream()
                .filter(b -> b.getRating() != null)
                .mapToInt(UserBook::getRating)
                .average()
                .orElse(0);
        return new LibraryStats(read, reading, toRead, dnf, Math.round(avgRating * 10.0) / 10.0);
    }

    public record LibraryStats(long read, long currentlyReading, long toRead, long didNotFinish, double avgRating) {}
}