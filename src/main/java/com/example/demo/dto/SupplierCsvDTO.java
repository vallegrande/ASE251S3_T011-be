package com.example.demo.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SupplierCsvDTO {

    @CsvBindByName(column = "supplierCode")
    private String supplierCode;

    @CsvBindByName(column = "businessName")
    private String businessName;

    @CsvBindByName(column = "docType")
    private String docType;

    @CsvBindByName(column = "docNumber")
    private String docNumber;

    @CsvBindByName(column = "phone")
    private String phone;

    @CsvBindByName(column = "email")
    private String email;

    @CsvBindByName(column = "address")
    private String address;

    @CsvBindByName(column = "ubigeoId")
    private String ubigeoId;

    @CsvBindByName(column = "contactPerson")
    private String contactPerson;

    @CsvBindByName(column = "isActive")
    private String isActive;
}
