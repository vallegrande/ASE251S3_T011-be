package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponseDTO {
    
    private Long idClient;
    private String name;
    private String lastname;
    private String docType;
    private String docNumber;
    private String email;
    private String phone;
    private Boolean status;
    
    // =============== AUDITORÍA ===============
    private LocalDateTime createdAt;      // Fecha y hora de REGISTRO
    private LocalDateTime updatedAt;      // Fecha y hora de EDICIÓN
    private LocalDateTime deletedAt;      // Fecha y hora de ELIMINACIÓN
    private LocalDateTime restoredAt;     // Fecha y hora de RESTAURACIÓN
    // =========================================
}
