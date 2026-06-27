package com.example.demo.dto;

import lombok.*;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryRequestDto {

    @NotNull(message = "El ID del producto es obligatorio")
    private Integer productId;

    @NotNull(message = "El ID de la tienda es obligatorio")
    private Integer storeId;

    @NotNull(message = "El stock actual es obligatorio")
    @Min(value = 0, message = "El stock actual no puede ser negativo")
    private Integer currentStock;

    private Integer minimumStock;
}
