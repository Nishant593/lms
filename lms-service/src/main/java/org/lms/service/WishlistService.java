package org.lms.service;

import org.lms.model.Book;
import org.lms.model.Wishlist;
import org.lms.repository.BookRepository;
import org.lms.repository.MemberRepository;
import org.lms.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;

    @Transactional
    public Wishlist addToWishlist(Wishlist wishlist) {
        // Prevent duplicate active entries
        boolean exists = wishlistRepository.existsByMemberMemberIdAndBookBookIdAndIsDeletedFalse(
                wishlist.getMember().getMemberId(),
                wishlist.getBook().getBookId()
        );

        if (exists) {
            throw new RuntimeException("Book is already in your wishlist.");
        }

        wishlist.setIsDeleted(false);
        return wishlistRepository.save(wishlist);
    }



    public Page<Wishlist> getMemberWishlist(Integer memberId, Pageable pageable) {

        // Optional: Verify if the member exists and is not deleted before fetching
        if (!memberRepository.existsById(memberId)) {
            throw new RuntimeException("Member not found with ID: " + memberId);
        }

        // Fetch only active (is_deleted = false) records for this member
        return wishlistRepository.findByMemberMemberIdAndIsDeletedFalse(memberId, pageable);
    }

    @Transactional
    public void removeFromWishlist(Integer wishlistId) {
        Wishlist entry = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new RuntimeException("Wishlist item not found"));

        entry.setIsDeleted(true);
        entry.setDeletedAt(LocalDateTime.now());
        wishlistRepository.save(entry);
    }

    public List<Wishlist> getActiveWishlistByBookId(Integer bookId) {
        Book book = bookRepository.findById(bookId).get();
        if (book == null || book.getIsDeleted()) {
            throw new RuntimeException("Book not found or has been deleted");
        }
        return wishlistRepository.findActiveWishlistByBookId(bookId);
    }

    public Wishlist getWishlist(Integer memberId, Integer bookId) {
        return wishlistRepository.findActiveWishlistByBookIdMemberId(bookId, memberId);
    }
}