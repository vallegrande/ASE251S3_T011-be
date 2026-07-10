package com.example.demo.Controller;

import com.example.demo.Service.OrderService;
import com.example.demo.dto.OrderRequestDto;
import com.example.demo.dto.OrderResponseDto;
import com.example.demo.model.Order;
import com.example.demo.Repository.OrderRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponseDto> createOrder(@Valid @RequestBody OrderRequestDto dto) {
        OrderResponseDto response = orderService.createOrder(dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        return ResponseEntity.ok(orderService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable Integer id) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Order order = orderOpt.get();
        return ResponseEntity.ok(orderService.mapToResponseDto(order, order.getTotalAmount()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponseDto> updateOrderStatus(@PathVariable Integer id, @RequestBody String newStatus) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Order order = orderOpt.get();
        // Validar que el estado sea permitido
        List<String> allowedStatuses = List.of("pendiente", "pagado", "enviado", "entregado", "cancelado");
        if (!allowedStatuses.contains(newStatus.toLowerCase())) {
            return ResponseEntity.badRequest().build();
        }
        order.setStatus(newStatus.toLowerCase());
        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.ok(orderService.mapToResponseDto(savedOrder, savedOrder.getTotalAmount()));
    }
}
