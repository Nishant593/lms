package org.lms.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.lms.model.BookInventory;
import org.lms.model.BookRent;
import org.lms.model.Member;
import org.lms.model.Wishlist;
import org.lms.repository.BookInventoryRepository;
import org.lms.repository.BookRentRepository;
import org.lms.repository.MemberRepository;
import org.lms.service.queue.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BookRentalService {

    private final BookInventoryRepository inventoryRepository;
    private final BookRentRepository bookRentRepository;
    private final WishlistService wishlistService;
    private final MemberRepository memberRepository;
    private final RabbitTemplate rabbitTemplate;

    // 1. RENT A BOOK
    @Transactional
    public BookRent rentBook(Integer bookId, Integer memberId) {
        // Find an active member
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        if (member.getIsDeleted()) {
            throw new RuntimeException("Active member not found (Member is deleted)");
        }

        // Find the first available copy in inventory
        BookInventory inventoryItem = inventoryRepository.findByBookIdAndStatus(bookId, "Available")
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No available copies for this book"));

        // Update Inventory status
        inventoryItem.setStatus("Borrowed");
        inventoryRepository.save(inventoryItem);

        // Create Rent Record
        BookRent rent = new BookRent();
        rent.setInventory(inventoryItem);
        rent.setMember(member);
        rent.setRentalStartDate(LocalDateTime.now());
        rent.setRentalDueDate(LocalDateTime.now().plusDays(14)); // 2-week rental policy

        Wishlist wishlist = wishlistService.getWishlist(memberId, bookId);
        if (wishlist != null && !wishlist.getIsDeleted()) {
            wishlistService.removeFromWishlist(wishlist.getId());
        }
        return bookRentRepository.save(rent);
    }

    // 2. RETURN A BOOK
    @Transactional
    public BookRent returnBook(Integer inventoryId, String returnCondition) {
        // 1. Find the active rental record (where return date is null)
        BookRent activeRent = bookRentRepository.findByInventoryBookInventoryIdAndRentalReturnDateIsNull(inventoryId)
                .orElseThrow(() -> new RuntimeException("No active rental record found for this physical copy."));

        // 2. Update the Rental record
        activeRent.setRentalReturnDate(LocalDateTime.now());

        // 3. Update the Inventory status and physical condition
        BookInventory inventoryItem = activeRent.getInventory();

        // Logic: If the book is returned "Damaged", we might set status to 'Maintenance'
        // instead of 'Available' so it can't be rented again immediately.
        if ("Damaged".equalsIgnoreCase(returnCondition)) {
            inventoryItem.setStatus("Maintenance");
        } else {
            inventoryItem.setStatus("Available");
        }

        inventoryItem.setBookCondition(returnCondition);
        inventoryRepository.save(inventoryItem);

        // 4. Save and return the updated rental record
        activeRent = bookRentRepository.save(activeRent);

        if (!"Damaged".equalsIgnoreCase(returnCondition)) {
            Map<String, Object> message = new HashMap<>();
            message.put("bookId", inventoryItem.getBook().getBookId());
            message.put("timestamp", LocalDateTime.now().toString());

            // 3. Send to RabbitMQ
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NAME,
                    RabbitMQConfig.ROUTING_KEY,
                    message
            );
            System.out.println("Message sent to RabbitMQ!");
        }

        return activeRent;
    }

    // 3. SELECT (Overdue books)
    public Page<BookRent> getOverdueRentals(Pageable pageable) {
        return bookRentRepository.findOverdueRentals(pageable);
    }
}