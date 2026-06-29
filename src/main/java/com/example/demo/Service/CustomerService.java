package com.example.demo.Service;

import com.example.demo.Repository.CustomerRepository;
import com.example.demo.dto.CustomerCsvDTO;
import com.example.demo.dto.CustomerRegistrationDto;
import com.example.demo.model.Customer;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;

    private final CustomerRepository customerRepository;
    private final TemplateEngine templateEngine;

    @Transactional
    public Customer registerCustomer(CustomerRegistrationDto dto) {
        if (customerRepository.findByCustomerCode(dto.getCustomerCode()).isPresent()) {
            throw new RuntimeException("Customer code already exists");
        }
        if (customerRepository.findByDocNumber(dto.getDocNumber()).isPresent()) {
            throw new RuntimeException("Documento ya registrado");
        }
        if (customerRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Email ya registrado");
        }

        Customer customer = new Customer();
        customer.setCustomerCode(dto.getCustomerCode());
        customer.setDocType(dto.getDocType());
        customer.setDocNumber(dto.getDocNumber());
        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setAddress(dto.getAddress());
        customer.setUbigeoId(dto.getUbigeoId());
        customer.setPassword(dto.getPassword());
        customer.setTotalVisits(dto.getTotalVisits() != null ? dto.getTotalVisits() : 0);
        customer.setLastPurchaseDate(dto.getLastPurchaseDate());
        customer.setCustomerSince(dto.getCustomerSince() != null ? dto.getCustomerSince() : LocalDate.now());
        customer.setNotes(dto.getNotes());
        customer.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        customer.setDeletedAt(null);
        customer.setRestoredAt(null);

        return customerRepository.save(customer);
    }

    public List<Customer> findAllActive() {
        return customerRepository.findAllActive();
    }

    public Optional<Customer> findById(Integer id) {
        return customerRepository.findById(id);
    }

    @Transactional
    public Customer updateCustomer(Integer id, CustomerRegistrationDto dto) {
        Optional<Customer> optionalCustomer = customerRepository.findById(id);
        if (optionalCustomer.isEmpty()) {
            throw new RuntimeException("Customer not found");
        }

        Customer customer = optionalCustomer.get();

        customer.setCustomerCode(dto.getCustomerCode());
        customer.setDocType(dto.getDocType());
        customer.setDocNumber(dto.getDocNumber());
        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setAddress(dto.getAddress());
        customer.setUbigeoId(dto.getUbigeoId());
        customer.setPassword(dto.getPassword());
        customer.setTotalVisits(dto.getTotalVisits() != null ? dto.getTotalVisits() : customer.getTotalVisits());
        customer.setLastPurchaseDate(dto.getLastPurchaseDate());
        customer.setCustomerSince(dto.getCustomerSince() != null ? dto.getCustomerSince() : customer.getCustomerSince());
        customer.setNotes(dto.getNotes());
        if (dto.getIsActive() != null) {
            customer.setIsActive(dto.getIsActive());
        }

        return customerRepository.save(customer);
    }

    @Transactional
    public void deleteLogical(Integer id) {
        Optional<Customer> optionalCustomer = customerRepository.findById(id);
        if (optionalCustomer.isEmpty()) {
            throw new RuntimeException("Customer not found");
        }

        Customer customer = optionalCustomer.get();
        customer.setIsActive(false);
        customer.setDeletedAt(LocalDateTime.now());
        customerRepository.save(customer);
    }

    @Transactional
    public void restore(Integer id) {
        Optional<Customer> optionalCustomer = customerRepository.findById(id);
        if (optionalCustomer.isEmpty()) {
            throw new RuntimeException("Customer not found");
        }

        Customer customer = optionalCustomer.get();
        customer.setIsActive(true);
        customer.setDeletedAt(null);
        customer.setRestoredAt(LocalDateTime.now());
        customerRepository.save(customer);
    }

    @Transactional
    public String importFromCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("El archivo CSV es obligatorio");
        }

        try (InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)) {
            List<CustomerCsvDTO> rows = new CsvToBeanBuilder<CustomerCsvDTO>(reader)
                    .withType(CustomerCsvDTO.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();

            List<Customer> customers = rows.stream()
                    .map(this::mapCsvToEntity)
                    .collect(Collectors.toList());

            customerRepository.saveAll(customers);
            return "Importación exitosa: " + customers.size() + " clientes registrados";
        } catch (Exception e) {
            throw new RuntimeException("Error al importar CSV: " + e.getMessage(), e);
        }
    }

    public byte[] exportToPdf(String filter) {
        List<Customer> customers = findByFilter(filter);

        Context context = new Context();
        context.setVariable("customers", customers);
        context.setVariable("filter", formatFilterLabel(filter));
        context.setVariable("generatedAt", LocalDateTime.now());

        String html = templateEngine.process("customer-report", context);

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
        List<Customer> customers = findByFilter(filter);

        String[] headers = {
                "customerCode", "docType", "docNumber", "firstName", "lastName",
                "email", "phone", "address", "ubigeoId", "totalVisits",
                "lastPurchaseDate", "customerSince", "notes", "isActive"
        };

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Clientes");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 1;
            for (Customer customer : customers) {
                Row row = sheet.createRow(rowIndex++);
                writeCustomerRow(row, customer, dataStyle);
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

    private List<Customer> findByFilter(String filter) {
        if (filter == null || filter.isBlank()) {
            return customerRepository.findAll();
        }
        if ("active".equalsIgnoreCase(filter)) {
            return customerRepository.findByIsActive(true);
        }
        if ("inactive".equalsIgnoreCase(filter)) {
            return customerRepository.findByIsActive(false);
        }
        return customerRepository.findAll();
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

    private Customer mapCsvToEntity(CustomerCsvDTO dto) {
        Customer customer = new Customer();
        customer.setCustomerCode(dto.getCustomerCode());
        customer.setDocType(dto.getDocType());
        customer.setDocNumber(dto.getDocNumber());
        customer.setFirstName(dto.getFirstName());
        customer.setLastName(dto.getLastName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setAddress(dto.getAddress());
        customer.setUbigeoId(parseInteger(dto.getUbigeoId()));
        customer.setPassword(dto.getPassword());
        customer.setTotalVisits(parseInteger(dto.getTotalVisits()) != null ? parseInteger(dto.getTotalVisits()) : 0);
        customer.setLastPurchaseDate(parseDate(dto.getLastPurchaseDate()));
        customer.setCustomerSince(parseDate(dto.getCustomerSince()) != null ? parseDate(dto.getCustomerSince()) : LocalDate.now());
        customer.setNotes(dto.getNotes());
        customer.setIsActive(parseBoolean(dto.getIsActive(), true));
        customer.setDeletedAt(null);
        customer.setRestoredAt(null);
        return customer;
    }

    private void writeCustomerRow(Row row, Customer customer, CellStyle dataStyle) {
        createCell(row, 0, customer.getCustomerCode(), dataStyle);
        createCell(row, 1, customer.getDocType(), dataStyle);
        createCell(row, 2, customer.getDocNumber(), dataStyle);
        createCell(row, 3, customer.getFirstName(), dataStyle);
        createCell(row, 4, customer.getLastName(), dataStyle);
        createCell(row, 5, customer.getEmail(), dataStyle);
        createCell(row, 6, customer.getPhone(), dataStyle);
        createCell(row, 7, customer.getAddress(), dataStyle);
        createCell(row, 8, customer.getUbigeoId(), dataStyle);
        createCell(row, 9, customer.getTotalVisits(), dataStyle);
        createCell(row, 10, customer.getLastPurchaseDate(), dataStyle);
        createCell(row, 11, customer.getCustomerSince(), dataStyle);
        createCell(row, 12, customer.getNotes(), dataStyle);
        createCell(row, 13, customer.getIsActive(), dataStyle);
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
        } else if (value instanceof LocalDate date) {
            cell.setCellValue(date.format(DATE_FORMAT));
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

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value.trim(), DATE_FORMAT);
    }

    private Boolean parseBoolean(String value, boolean defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        String normalized = value.trim().toLowerCase();
        return "true".equals(normalized) || "1".equals(normalized) || "si".equals(normalized) || "yes".equals(normalized);
    }
}
