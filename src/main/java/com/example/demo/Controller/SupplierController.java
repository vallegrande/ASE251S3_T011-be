package com.example.demo.Controller;

import com.example.demo.model.Supplier;
import com.example.demo.Service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = {"/api/suppliers", "/v1/api/supplier"})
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

    @PostMapping("/import")
    public ResponseEntity<Map<String, String>> importSuppliers(@RequestParam("file") MultipartFile file) {
        String message = service.importFromCsv(file);
        return ResponseEntity.ok(Map.of("message", message));
    }

    @GetMapping({"/pdf", "/pdf/{filter}"})
    public ResponseEntity<byte[]> exportSuppliersPdf(@PathVariable(required = false) String filter) {
        byte[] pdf = service.exportToPdf(filter);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=proveedores-reporte.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping({"/excel", "/excel/{filter}"})
    public ResponseEntity<byte[]> exportSuppliersExcel(@PathVariable(required = false) String filter) {
        byte[] excel = service.exportToExcel(filter);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=proveedores-reporte.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excel);
    }
}