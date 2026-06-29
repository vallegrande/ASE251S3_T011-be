package com.example.demo.Service;

import com.example.demo.model.Supplier;
import com.example.demo.Repository.SupplierRepository;
import com.example.demo.dto.SupplierCsvDTO;
import com.opencsv.bean.CsvToBeanBuilder;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository repository;
    private final TemplateEngine templateEngine;

    public List<Supplier> listarTodos() {
        return repository.findAll();
    }

    public List<Supplier> listarActivos() {
        return repository.findByIsActive(true);
    }

    public Supplier buscarPorId(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con ID: " + id));
    }

    @Transactional
    public Supplier crear(Supplier supplier) {
        supplier.setIsActive(true);
        supplier.setDeletedAt(null);
        supplier.setRestoredAt(null);
        return repository.save(supplier);
    }

    @Transactional
    public Supplier actualizar(Integer id, Supplier supplierActualizado) {
        Supplier supplier = buscarPorId(id);

        supplier.setSupplierCode(supplierActualizado.getSupplierCode());
        supplier.setBusinessName(supplierActualizado.getBusinessName());
        supplier.setDocType(supplierActualizado.getDocType());
        supplier.setDocNumber(supplierActualizado.getDocNumber());
        supplier.setPhone(supplierActualizado.getPhone());
        supplier.setEmail(supplierActualizado.getEmail());
        supplier.setAddress(supplierActualizado.getAddress());
        supplier.setUbigeoId(supplierActualizado.getUbigeoId());
        supplier.setContactPerson(supplierActualizado.getContactPerson());
        if (supplierActualizado.getIsActive() != null) {
            supplier.setIsActive(supplierActualizado.getIsActive());
        }
        supplier.setUpdatedAt(LocalDateTime.now());

        return repository.save(supplier);
    }

    @Transactional
    public void eliminarLogico(Integer id) {
        Supplier supplier = buscarPorId(id);
        supplier.setIsActive(false);
        supplier.setDeletedAt(LocalDateTime.now());
        repository.save(supplier);
    }

    @Transactional
    public void restaurar(Integer id) {
        Supplier supplier = buscarPorId(id);
        supplier.setIsActive(true);
        supplier.setDeletedAt(null);
        supplier.setRestoredAt(LocalDateTime.now());
        repository.save(supplier);
    }

    @Transactional
    public String importFromCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("El archivo CSV es obligatorio");
        }

        try (InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)) {
            List<SupplierCsvDTO> rows = new CsvToBeanBuilder<SupplierCsvDTO>(reader)
                    .withType(SupplierCsvDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();

            List<Supplier> suppliers = rows.stream()
                    .map(this::mapCsvToEntity)
                    .collect(Collectors.toList());

            repository.saveAll(suppliers);
            return "Importación exitosa: " + suppliers.size() + " proveedores registrados";
        } catch (Exception e) {
            throw new RuntimeException("Error al importar CSV: " + e.getMessage(), e);
        }
    }

    public byte[] exportToPdf(String filter) {
        List<Supplier> suppliers = findByFilter(filter);

        Context context = new Context();
        context.setVariable("suppliers", suppliers);
        context.setVariable("filter", formatFilterLabel(filter));
        context.setVariable("generatedAt", LocalDateTime.now());

        String html = templateEngine.process("supplier-report", context);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar PDF: " + e.getMessage(), e);
        }
    }

    public byte[] exportToExcel(String filter) {
        List<Supplier> suppliers = findByFilter(filter);

        String[] headers = {
                "supplierCode", "businessName", "docType", "docNumber",
                "phone", "email", "address", "ubigeoId", "contactPerson", "isActive"
        };

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Proveedores");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (Supplier supplier : suppliers) {
                Row row = sheet.createRow(rowIndex++);
                writeSupplierRow(row, supplier, dataStyle);
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar Excel: " + e.getMessage(), e);
        }
    }

    private List<Supplier> findByFilter(String filter) {
        if (filter == null || filter.isBlank()) {
            return repository.findAll();
        }
        if ("active".equalsIgnoreCase(filter)) {
            return repository.findByIsActive(true);
        }
        if ("inactive".equalsIgnoreCase(filter)) {
            return repository.findByIsActive(false);
        }
        return repository.findAll();
    }

    private String formatFilterLabel(String filter) {
        if (filter == null || filter.isBlank()) {
            return "Todos";
        }
        if ("active".equalsIgnoreCase(filter)) {
            return "Activos";
        }
        if ("inactive".equalsIgnoreCase(filter)) {
            return "Inactivos";
        }
        return "Todos";
    }

    private Supplier mapCsvToEntity(SupplierCsvDTO dto) {
        Supplier supplier = new Supplier();
        supplier.setSupplierCode(dto.getSupplierCode());
        supplier.setBusinessName(dto.getBusinessName());
        supplier.setDocType(dto.getDocType());
        supplier.setDocNumber(dto.getDocNumber());
        supplier.setPhone(dto.getPhone());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        supplier.setUbigeoId(parseInteger(dto.getUbigeoId()));
        supplier.setContactPerson(dto.getContactPerson());
        supplier.setIsActive(parseBoolean(dto.getIsActive(), true));
        supplier.setDeletedAt(null);
        supplier.setRestoredAt(null);
        return supplier;
    }

    private void writeSupplierRow(Row row, Supplier supplier, CellStyle dataStyle) {
        createCell(row, 0, supplier.getSupplierCode(), dataStyle);
        createCell(row, 1, supplier.getBusinessName(), dataStyle);
        createCell(row, 2, supplier.getDocType(), dataStyle);
        createCell(row, 3, supplier.getDocNumber(), dataStyle);
        createCell(row, 4, supplier.getPhone(), dataStyle);
        createCell(row, 5, supplier.getEmail(), dataStyle);
        createCell(row, 6, supplier.getAddress(), dataStyle);
        createCell(row, 7, supplier.getUbigeoId(), dataStyle);
        createCell(row, 8, supplier.getContactPerson(), dataStyle);
        createCell(row, 9, supplier.getIsActive(), dataStyle);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        XSSFCellStyle style = ((XSSFWorkbook) workbook).createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 0x1B, (byte) 0x5E, (byte) 0x20}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private void createCell(Row row, int column, Object value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value == null) {
            cell.setBlank();
        } else if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
        } else if (value instanceof Boolean bool) {
            cell.setCellValue(bool);
        } else {
            cell.setCellValue(value.toString());
        }
        cell.setCellStyle(style);
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Integer.parseInt(value.trim());
    }

    private Boolean parseBoolean(String value, boolean defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        String normalized = value.trim().toLowerCase();
        return "true".equals(normalized) || "1".equals(normalized) || "si".equals(normalized) || "yes".equals(normalized);
    }
}
