package org.example.readingtracker.controller;

import lombok.RequiredArgsConstructor;
import org.example.readingtracker.dto.UserBookDto;
import org.example.readingtracker.dto.UserBookUpdateRequest;
import org.example.readingtracker.model.ReadingStatus;
import org.example.readingtracker.service.UserBookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/library")
public class LibraryController {

    private final UserBookService userBookService;

    @GetMapping
    public String library(@RequestParam(required = false) ReadingStatus status, Model model) {
        List<UserBookDto> books = status != null
                ? userBookService.getByStatus(status)
                : userBookService.getAll();

        Map<ReadingStatus, List<UserBookDto>> grouped = userBookService.getAllGroupedByStatus();

        model.addAttribute("books", books);
        model.addAttribute("grouped", grouped);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", ReadingStatus.values());
        model.addAttribute("stats", userBookService.getStats());
        return "library";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        return userBookService.getById(id)
                .map(userBook -> {
                    model.addAttribute("userBook", userBook);
                    model.addAttribute("statuses", ReadingStatus.values());
                    return "library-detail";
                })
                .orElse("redirect:/library");
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @ModelAttribute UserBookUpdateRequest request) {
        userBookService.update(id, request);
        return "redirect:/library/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        userBookService.delete(id);
        return "redirect:/library";
    }
}