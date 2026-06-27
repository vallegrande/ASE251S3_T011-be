package com.example.demo.Repository;

import com.example.demo.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    Optional<Cart> findByCartToken(String cartToken);
    Optional<Cart> findByCustomerId(Integer customerId);
}
