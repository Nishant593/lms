package org.lms.repository;

import org.lms.model.BookRent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookRentRepository extends JpaRepository<BookRent, Integer> {

    // Find a rental by the specific physical book copy that hasn't been returned yet
    Optional<BookRent> findByInventoryIdAndRentalReturnDateIsNull(Integer inventoryId);

    Page<BookRent> findByMemberMemberIdAndRentalReturnDateIsNull(Integer memberId, Pageable pageable);

    @Query("SELECT r FROM BookRent r WHERE r.rentalReturnDate IS NULL AND r.rentalDueDate < CURRENT_TIMESTAMP")
    Page<BookRent> findOverdueRentals(Pageable pageable);

    boolean existsByMemberMemberIdAndRentalReturnDateIsNull(Integer memberId);

    Optional<BookRent> findByInventoryBookInventoryIdAndRentalReturnDateIsNull(Integer inventoryId);

}