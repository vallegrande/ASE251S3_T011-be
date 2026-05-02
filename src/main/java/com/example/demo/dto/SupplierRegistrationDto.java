package com.example.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SupplierRegistrationDto {

    private String supplierCode;
    private String farmName;
    private String docType;
    private String docNumber;
    private String phone;
    private String email;
    private String responsableName;
    private Boolean status;
}