package com.example.demo.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Supplier")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSupplier;

    @Column(length = 20)
    private String supplierCode;

    @Column(nullable = false, length = 100)
    private String farmName;

    @Column(length = 20)
    private String docType;

    @Column(length = 15)
    private String docNumber;

    @Column(length = 15)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(length = 50)
    private String responsableName;

    @Column(columnDefinition = "BIT DEFAULT 1")
    private Boolean status = true;

    // 🔥 CAMPOS DE AUDITORÍA
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "restored_at")
    private LocalDateTime restoredAt;
}