package org.lms.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonBackReference;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(name = "book_rent")
@Data
@NoArgsConstructor
public class BookRent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id", nullable = false)
    @JsonBackReference(value = "inventory-rentals")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private BookInventory inventory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    @JsonBackReference(value = "member-rentals")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Member member;

    @Column(name = "rental_start_date")
    private LocalDateTime rentalStartDate = LocalDateTime.now();

    @Column(name = "rental_due_date", nullable = false)
    private LocalDateTime rentalDueDate;

    @Column(name = "rental_return_date")
    private LocalDateTime rentalReturnDate;
}
