package com.example.demo.dto;

import com.opencsv.bean.CsvBindByName;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CustomerCsvDTO {

    @CsvBindByName(column = "customerCode")
    private String customerCode;

    @CsvBindByName(column = "docType")
    private String docType;

    @CsvBindByName(column = "docNumber")
    private String docNumber;

    @CsvBindByName(column = "firstName")
    private String firstName;

    @CsvBindByName(column = "lastName")
    private String lastName;

    @CsvBindByName(column = "email")
    private String email;

    @CsvBindByName(column = "phone")
    private String phone;

    @CsvBindByName(column = "address")
    private String address;

    @CsvBindByName(column = "ubigeoId")
    private String ubigeoId;

    @CsvBindByName(column = "password")
    private String password;

    @CsvBindByName(column = "totalVisits")
    private String totalVisits;

    @CsvBindByName(column = "lastPurchaseDate")
    private String lastPurchaseDate;

    @CsvBindByName(column = "customerSince")
    private String customerSince;

    @CsvBindByName(column = "notes")
    private String notes;

    @CsvBindByName(column = "isActive")
    private String isActive;
}
