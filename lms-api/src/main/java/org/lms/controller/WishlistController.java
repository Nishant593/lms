package org.lms.controller;

import org.lms.model.Book;
import org.lms.model.Member;
import org.lms.model.Wishlist;
import org.lms.service.BookService;
import org.lms.service.MemberService;
import org.lms.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;
    private final MemberService memberService;
    private final BookService bookService;

    /**
     * Add a book to a member's wishlist.
     * POST /api/wishlist?memberId=1&bookId=10
     */
    @PostMapping
    public ResponseEntity<Wishlist> addToWishlist(
            @RequestParam Integer memberId,
            @RequestParam Integer bookId) {
        Member member = memberService.getMemberById(memberId);
        Book book = bookService.getBookById(bookId);

        if (member == null || member.getIsDeleted() || book == null || book.getIsDeleted()) {
            throw new RuntimeException("Either Member or Book does not exist.");
        }
        Wishlist wishlist = new Wishlist();
        wishlist.setBook(book);
        wishlist.setMember(member);
        wishlist.setCreatedAt(LocalDateTime.now());
        wishlist.setIsDeleted(false);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(wishlistService.addToWishlist(wishlist));
    }

    /**
     * Get a paginated list of a specific member's active wishlist.
     * GET /api/wishlist/member/1?page=0&size=5
     */
    @GetMapping("/member/{memberId}")
    public ResponseEntity<Page<Wishlist>> getMemberWishlist(
            @PathVariable Integer memberId,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(wishlistService.getMemberWishlist(memberId, pageable));
    }

    /**
     * Soft delete an item from the wishlist.
     * DELETE /api/wishlist/5
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFromWishlist(@PathVariable Integer id) {
        wishlistService.removeFromWishlist(id);
        return ResponseEntity.noContent().build();
    }
}