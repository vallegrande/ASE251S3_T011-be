package com.example.demo.dto;

import lombok.*;
import jakarta.validation.constraints.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequestDto {

    @NotNull(message = "El ID del cliente es obligatorio")
    private Integer customerId;

    @NotNull(message = "El ID de la tienda es obligatorio")
    private Integer storeId;

    private Integer deliveryPersonId;

    @NotBlank(message = "El tipo de entrega es obligatorio")
    private String deliveryType;

    private String deliveryAddress;

    @NotBlank(message = "El método de pago es obligatorio")
    private String method;

    private Integer installmentQuantity;

    @NotEmpty(message = "La orden debe tener al menos un detalle")
    private List<OrderDetailRequestDto> details;
}
