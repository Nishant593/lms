package org.lms.controller;

import org.lms.model.BookRent;
import org.lms.service.BookRentalService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final BookRentalService rentService;

    // POST /api/rentals/rent?bookId=1&memberId=5
    @PostMapping("/rent")
    public ResponseEntity<BookRent> rentBook(@RequestParam Integer bookId, @RequestParam Integer memberId) {
        return ResponseEntity.ok(rentService.rentBook(bookId, memberId));
    }

    @PutMapping("/return/{inventoryId}")
    public ResponseEntity<BookRent> returnBook(
            @PathVariable Integer inventoryId,
            @RequestParam(defaultValue = "Good") String condition) {

        return ResponseEntity.ok(rentService.returnBook(inventoryId, condition));
    }

    @GetMapping("/overdue")
    public ResponseEntity<Page<BookRent>> getOverdue(Pageable pageable) {
        return ResponseEntity.ok(rentService.getOverdueRentals(pageable));
    }
}