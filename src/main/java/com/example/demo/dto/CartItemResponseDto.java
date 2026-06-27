package com.example.demo.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponseDto {

    private Integer id;
    private Integer productId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private LocalDateTime addedAt;
}
