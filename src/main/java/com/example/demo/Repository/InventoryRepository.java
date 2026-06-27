package com.example.demo.Repository;

import com.example.demo.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {
    Optional<Inventory> findByProductIdAndStoreId(Integer productId, Integer storeId);
    List<Inventory> findByStoreId(Integer storeId);
}
