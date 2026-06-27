package com.example.demo.Controller;

import com.example.demo.model.Supplier;
import com.example.demo.Service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping(path = {"/api/suppliers"})
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService service;

    @GetMapping
    public List<Supplier> listarTodos() {
        return service.listarTodos();
    }

    @GetMapping("/activos")
    public List<Supplier> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/{id}")
    public Supplier obtenerPorId(@PathVariable Integer id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public Supplier crear(@Valid @RequestBody Supplier supplier) {
        return service.crear(supplier);
    }

    @PutMapping("/{id}")
    public Supplier actualizar(@PathVariable Integer id, @Valid @RequestBody Supplier supplier) {
        return service.actualizar(id, supplier);
    }

    @PatchMapping("/{id}/eliminar")
    public ResponseEntity<Void> eliminarLogico(@PathVariable Integer id) {
        service.eliminarLogico(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/restaurar")
    public ResponseEntity<Void> restaurar(@PathVariable Integer id) {
        service.restaurar(id);
        return ResponseEntity.noContent().build();
    }
}