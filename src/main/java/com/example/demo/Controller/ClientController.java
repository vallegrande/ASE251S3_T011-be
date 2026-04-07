package com.example.demo.Controller;


import com.example.demo.model.Client;
import com.example.demo.Service.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin(origins = "*")
public class ClientController {

    @Autowired
    private ClientService service;

    @GetMapping
    public List<Client> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/activos")
    public List<Client> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/{id}")
    public Client obtenerPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public Client crear(@RequestBody Client client) {
        return service.crear(client);
    }

    @PutMapping("/{id}")
    public Client actualizar(@PathVariable Long id, @RequestBody Client client) {
        return service.actualizar(id, client);
    }

    @PatchMapping("/{id}/eliminar")
    public ResponseEntity<Void> eliminarLogico(@PathVariable Long id) {
        service.eliminarLogico(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/restaurar")
    public ResponseEntity<Void> restaurar(@PathVariable Long id) {
        service.restaurar(id);
        return ResponseEntity.noContent().build();
    }
}