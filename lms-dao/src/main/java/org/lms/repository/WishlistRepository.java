package org.lms.repository;

import org.lms.model.Wishlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Integer> {
    // For the Notifier: Find active entries for a specific book
    List<Wishlist> findByBookBookIdAndIsDeletedFalseOrderByCreatedAtAsc(Integer bookId);

    // For the Member Profile: Show their active wishlist
    Page<Wishlist> findByMemberMemberIdAndIsDeletedFalse(Integer memberId, Pageable pageable);

    // Check if item already exists to prevent duplicates
    boolean existsByMemberMemberIdAndBookBookIdAndIsDeletedFalse(Integer memberId, Integer bookId);

    @Query("SELECT w FROM Wishlist w WHERE w.book.bookId = :bookId AND w.isDeleted = false")
    List<Wishlist> findActiveWishlistByBookId(@Param("bookId") Integer bookId);

    @Query("SELECT w FROM Wishlist w WHERE w.book.bookId = :bookId AND w.member.memberId = :memberId AND w.isDeleted = false")
    Wishlist findActiveWishlistByBookIdMemberId(@Param("bookId") Integer bookId, @Param("memberId") Integer memberId);
}