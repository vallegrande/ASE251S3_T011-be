package com.example.demo.Controller;

import com.example.demo.Repository.OrderDetailRepository;
import com.example.demo.dto.OrderDetailResponseDto;
import com.example.demo.model.OrderDetail;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/order-details")
@RequiredArgsConstructor
public class OrderDetailController {

    private final OrderDetailRepository orderDetailRepository;

    @GetMapping
    public ResponseEntity<List<OrderDetailResponseDto>> getAllOrderDetails() {
        List<OrderDetailResponseDto> details = orderDetailRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDetailResponseDto> getOrderDetailById(@PathVariable Integer id) {
        Optional<OrderDetail> detailOpt = orderDetailRepository.findById(id);
        return detailOpt.map(detail -> ResponseEntity.ok(mapToDto(detail)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<OrderDetailResponseDto>> getOrderDetailsByOrderId(@PathVariable Integer orderId) {
        List<OrderDetailResponseDto> details = orderDetailRepository.findByOrderId(orderId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(details);
    }

    private OrderDetailResponseDto mapToDto(OrderDetail detail) {
        OrderDetailResponseDto dto = new OrderDetailResponseDto();
        dto.setId(detail.getId());
        dto.setProductId(detail.getProduct().getId());
        dto.setQuantity(detail.getQuantity());
        dto.setUnitPrice(detail.getUnitPrice());
        return dto;
    }
}
