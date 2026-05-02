package com.example.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryRegistrationDto {

    private String name;
    private String description;
    private Long parentCategoryId;
    private Boolean isActive;
}