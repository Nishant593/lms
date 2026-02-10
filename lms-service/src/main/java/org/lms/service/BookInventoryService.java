package org.lms.service;

import org.lms.model.Book;
import org.lms.model.BookInventory;
import org.lms.repository.BookInventoryRepository;
import org.lms.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookInventoryService {

    private final BookInventoryRepository inventoryRepository;
    private final BookRepository bookRepository;

    /**
     * Adds a specific quantity of physical copies for an existing book.
     */
    @Transactional
    public List<BookInventory> addStock(Integer bookId, int quantity) {
        // 1. Verify the book exists
        Book book = bookRepository.findById(bookId)
                .filter(b -> !b.getIsDeleted())
                .orElseThrow(() -> new RuntimeException("Cannot add inventory: Book not found or deleted."));

        List<BookInventory> newCopies = new ArrayList<>();

        // 2. Create 'n' individual inventory records
        for (int i = 0; i < quantity; i++) {
            BookInventory copy = new BookInventory();
            copy.setBook(book);
            copy.setBarcode(String.valueOf(UUID.randomUUID()));
            copy.setStatus("Available");
            newCopies.add(copy);
        }

        // 3. Batch save for efficiency
        return inventoryRepository.saveAll(newCopies);
    }

    /**
     * Returns the current count of available copies for a book.
     */
    public long getAvailableCount(Integer bookId) {
        return inventoryRepository.countByBookBookIdAndStatus(bookId, "Available");
    }

    @Transactional
    public void bulkRemoveInventory(List<Integer> inventoryIds) {
        List<BookInventory> items = inventoryRepository.findAllById(inventoryIds);

        items.forEach(item -> {
            // Business Rule: Don't delete if currently borrowed
            if ("Borrowed".equals(item.getStatus())) {
                throw new RuntimeException("Cannot delete Copy ID " + item.getId() + " because it is currently out.");
            }
            item.setStatus("Removed"); // Or use an isDeleted flag
        });

        inventoryRepository.saveAll(items);
    }
}