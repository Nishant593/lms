package org.lms.controller;

import org.lms.model.Book;
import org.lms.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final BookService bookService;

    /**
     * Universal search for books by title or author name.
     * Example: GET /api/search/books?q=Orwell&page=0&size=10
     */
    @GetMapping("/books")
    public ResponseEntity<Page<Book>> searchBooks(
            @RequestParam(name = "q") String query,
            @PageableDefault(size = 10, sort = "title") Pageable pageable) {

        return ResponseEntity.ok(bookService.searchBooks(query, pageable));
    }
}