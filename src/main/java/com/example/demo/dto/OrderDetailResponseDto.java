package com.example.demo.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponseDto {

    private Integer id;
    private Integer productId;
    private Integer quantity;
    private BigDecimal unitPrice;
}
