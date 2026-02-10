package org.lms.controller;

import org.lms.service.BookInventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final BookInventoryService inventoryService;

    @PostMapping("/add")
    public ResponseEntity<String> addStock(
            @RequestParam Integer bookId,
            @RequestParam int quantity) {

        inventoryService.addStock(bookId, quantity);
        return ResponseEntity.ok(quantity + " copies added successfully for Book ID: " + bookId);
    }

    @DeleteMapping("/bulk-remove")
    public ResponseEntity<Void> removeMultiple(@RequestBody List<Integer> ids) {
        inventoryService.bulkRemoveInventory(ids);
        return ResponseEntity.noContent().build();
    }
}