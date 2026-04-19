package com.example.demo.Controller;


import com.example.demo.model.Client;
import com.example.demo.dto.ClientResponseDTO;
import com.example.demo.Service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = "*")
public class ClientController {

    @Autowired
    private ClientService service;

    @GetMapping
    public List<ClientResponseDTO> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/activos")
    public List<ClientResponseDTO> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/{id}")
    public ClientResponseDTO obtenerPorId(@PathVariable Long id) {
        return service.buscarPorIdDTO(id);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@RequestBody Client client) {
        ClientResponseDTO clientCreado = service.crear(client);
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Cliente registrado exitosamente");
        response.put("cliente", clientCreado);
        response.put("fechaCreacion", clientCreado.getCreatedAt());
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Long id, @RequestBody Client client) {
        ClientResponseDTO clientActualizado = service.actualizar(id, client);
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Cliente actualizado exitosamente");
        response.put("cliente", clientActualizado);
        response.put("fechaActualizacion", clientActualizado.getUpdatedAt());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/eliminar")
    public ResponseEntity<Map<String, Object>> eliminarLogico(@PathVariable Long id) {
        ClientResponseDTO clientEliminado = service.eliminarLogico(id);
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Cliente eliminado (lógicamente) exitosamente");
        response.put("cliente", clientEliminado);
        response.put("clientId", id);
        response.put("estado", "Inactivo");
        response.put("fechaEliminacion", clientEliminado.getDeletedAt());
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/restaurar")
    public ResponseEntity<Map<String, Object>> restaurar(@PathVariable Long id) {
        ClientResponseDTO clientRestaurado = service.restaurar(id);
        Map<String, Object> response = new HashMap<>();
        response.put("mensaje", "Cliente restaurado exitosamente");
        response.put("cliente", clientRestaurado);
        response.put("clientId", id);
        response.put("estado", "Activo");
        response.put("fechaRestauracion", clientRestaurado.getRestoredAt());
        return ResponseEntity.ok(response);
    }
}