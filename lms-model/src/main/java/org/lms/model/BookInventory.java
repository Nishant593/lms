package org.lms.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "book_inventory")
@Data
public class BookInventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_inventory_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    @JsonBackReference(value = "book-inventory")
    private Book book;

    @Column(nullable = false, unique = true)
    private String barcode;

    private String status = "Available";

    private String bookCondition = "New";

    private Boolean isDeleted = false;
    private LocalDateTime deletedAt;

    @OneToMany(mappedBy = "inventory")
    @JsonManagedReference(value = "inventory-rentals")
    private List<BookRent> rentals;
}