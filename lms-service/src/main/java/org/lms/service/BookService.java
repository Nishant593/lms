package org.lms.service;

import org.lms.model.Author;
import org.lms.model.Book;
import org.lms.repository.AuthorRepository;
import org.lms.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    // 1. SELECT (Paginated)
    public Page<Book> getAllActiveBooks(Pageable pageable) {
        // We only want books where isDeleted is false
        return bookRepository.findByIsDeletedFalse(pageable);
    }

    // 2. CREATE
    @Transactional
    public Book createBook(Book book) {
        Book existingBook = getBookByIsbn(book.getIsbn());
        if (existingBook != null) {
            if (existingBook.getIsDeleted()) {
                existingBook.setIsDeleted(false);
                existingBook.setDeletedAt(null);
                return bookRepository.save(existingBook);
            }
            return existingBook;
        }

        Set<Author> managedAuthors = book.getAuthors().stream()
                .map(author -> authorRepository.findById(author.getId())
                        .orElseThrow(() -> new RuntimeException("Author not found with ID: " + author.getId())))
                .collect(Collectors.toSet());
        book.setAuthors(managedAuthors);
        book.setIsDeleted(false);
        return bookRepository.save(book);
    }

    private Book getBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    // 3. UPDATE
    @Transactional
    public Book updateBook(Integer id, Book bookDetails) {
        Book existingBook = getBookById(id);

        existingBook.setTitle(bookDetails.getTitle());
        existingBook.setIsbn(bookDetails.getIsbn());
        existingBook.setPublishedYear(bookDetails.getPublishedYear());
        existingBook.setAuthors(bookDetails.getAuthors());
        existingBook.setIsDeleted(bookDetails.getIsDeleted());
        existingBook.setDeletedAt(bookDetails.getDeletedAt());

        Set<Author> managedAuthors = bookDetails.getAuthors().stream()
                .map(author -> authorRepository.findById(author.getId())
                        .orElseThrow(() -> new RuntimeException("Author not found with ID: " + author.getId())))
                .collect(Collectors.toSet());
        existingBook.setAuthors(managedAuthors);

        return bookRepository.save(existingBook);
    }

    public Book getBookById(Integer id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        if (book == null || book.getIsDeleted()) {
            throw new RuntimeException("Book not found or has been deleted");
        }
        Set<Author> managedAuthors = book.getAuthors().stream()
                .map(author -> authorRepository.findById(author.getId())
                        .orElseThrow(() -> new RuntimeException("Author not found with ID: " + author.getId())))
                .collect(Collectors.toSet());
        book.setAuthors(managedAuthors);
        return book;
    }

    // 4. SOFT DELETE
    @Transactional
    public void softDeleteBook(Integer id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        book.setIsDeleted(true);
        book.setDeletedAt(LocalDateTime.now());
        bookRepository.save(book);
    }

    public Page<Book> searchBooks(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            return bookRepository.findByIsDeletedFalse(pageable);
        }
        return bookRepository.searchBooks(query, pageable);
    }
}