package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRegistrationDto {

    // Campos de Person
    private String firstName;
    private String lastName;
    private String docType;
    private String docNumber;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime registrationDate;
    private Boolean isActive;

    // Campos de Customer
    private String customerCode;
    private Integer totalVisits;
    private LocalDateTime lastPurchaseDate;
    private LocalDateTime customerSince;
    private String notes;
}