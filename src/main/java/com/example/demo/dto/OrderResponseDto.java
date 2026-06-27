package com.example.demo.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDto {

    private Integer id;
    private Integer customerId;
    private Integer storeId;
    private Integer deliveryPersonId;
    private LocalDateTime orderDate;
    private String status;
    private String deliveryType;
    private String deliveryAddress;
    private LocalDateTime deliveryDate;
    private BigDecimal totalAmount;
    private List<OrderDetailResponseDto> details;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
