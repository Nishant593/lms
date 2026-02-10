package org.lms.repository;

import jakarta.persistence.LockModeType;
import org.lms.model.BookInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookInventoryRepository extends JpaRepository<BookInventory, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bi FROM BookInventory bi WHERE bi.book.id = :bookId AND bi.status = :status")
    List<BookInventory> findByBookIdAndStatus(@Param("bookId") Integer bookId, @Param("status") String status);
    //@Query("SELECT bi FROM BookInventory bi WHERE bi.book.bookId = :bookId AND bi.status = 'Available'")
    //List<BookInventory> findByBookBookIdAndStatus(Integer bookId, String status);

    long countByBookBookIdAndStatus(Integer bookId, String status);
}