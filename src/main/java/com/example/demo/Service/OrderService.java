package com.example.demo.Service;

import com.example.demo.Repository.*;
import com.example.demo.dto.*;
import com.example.demo.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    @Transactional
    public OrderResponseDto createOrder(OrderRequestDto dto) {
        // 1. Validar Cliente
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // 2. Validar Tienda
        Store store = storeRepository.findById(dto.getStoreId())
                .orElseThrow(() -> new RuntimeException("Tienda no encontrada"));

        // 3. Validar Usuario (si aplica)
        User user = null;
        if (dto.getDeliveryPersonId() != null) {
            user = userRepository.findById(dto.getDeliveryPersonId())
                    .orElseThrow(() -> new RuntimeException("Usuario/Empleado no encontrado"));
        }

        // 4. Crear Cabecera de Orden
        Order order = new Order();
        order.setCustomer(customer);
        order.setStore(store);
        order.setDeliveryPerson(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("pagado"); // Sincronizado con data.sql
        order.setDeliveryType(dto.getDeliveryType().toLowerCase()); // delivery o recogida
        order.setDeliveryAddress(dto.getDeliveryAddress());

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 5. Procesar Detalles y Stock
        for (OrderDetailRequestDto detailDto : dto.getDetails()) {
            Product product = productRepository.findById(detailDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + detailDto.getProductId()));

            // Verificar Stock
            Inventory inventory = inventoryRepository.findByProductIdAndStoreId(product.getId(), store.getId())
                    .orElseThrow(() -> new RuntimeException("No hay inventario para el producto en esta tienda"));

            if (inventory.getCurrentStock() < detailDto.getQuantity()) {
                throw new RuntimeException("Stock insuficiente para el producto: " + product.getName());
            }

            // Restar Stock
            inventory.setCurrentStock(inventory.getCurrentStock() - detailDto.getQuantity());
            inventoryRepository.save(inventory);

            // Crear Detalle
            OrderDetail detail = new OrderDetail();
            detail.setProduct(product);
            detail.setQuantity(detailDto.getQuantity());
            detail.setUnitPrice(product.getBasePrice());
            BigDecimal itemSubtotal = product.getBasePrice().multiply(BigDecimal.valueOf(detailDto.getQuantity()));
            
            order.addDetail(detail);
            totalAmount = totalAmount.add(itemSubtotal);
        }

        // 6. Setear Total en Orden
        order.setTotalAmount(totalAmount);

        // 7. Guardar Orden (Cascade guarda detalles)
        Order savedOrder = orderRepository.save(order);

        // 8. Registrar Pago
        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setMethod(dto.getMethod());
        payment.setAmount(totalAmount);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setInstallmentQuantity(dto.getInstallmentQuantity() != null ? dto.getInstallmentQuantity() : 1);
        payment.setPaymentStatus("pagado"); // Sincronizado con data.sql (CHK_payment_status)
        paymentRepository.save(payment);

        return mapToResponseDto(savedOrder, totalAmount);
    }

    public List<OrderResponseDto> findAll() {
        return orderRepository.findAll().stream()
                .map(order -> mapToResponseDto(order, order.getTotalAmount()))
                .collect(Collectors.toList());
    }

    private OrderResponseDto mapToResponseDto(Order order, BigDecimal totalAmount) {
        OrderResponseDto response = new OrderResponseDto();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomer().getId());
        response.setStoreId(order.getStore().getId());
        if (order.getDeliveryPerson() != null) {
            response.setDeliveryPersonId(order.getDeliveryPerson().getId());
        }
        response.setOrderDate(order.getOrderDate());
        response.setStatus(order.getStatus());
        response.setDeliveryType(order.getDeliveryType());
        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setDeliveryDate(order.getDeliveryDate());
        response.setTotalAmount(totalAmount);
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());

        List<OrderDetailResponseDto> details = order.getDetails().stream().map(d -> {
            OrderDetailResponseDto dDto = new OrderDetailResponseDto();
            dDto.setId(d.getId());
            dDto.setProductId(d.getProduct().getId());
            dDto.setQuantity(d.getQuantity());
            dDto.setUnitPrice(d.getUnitPrice());
            return dDto;
        }).collect(Collectors.toList());

        response.setDetails(details);
        return response;
    }
}
