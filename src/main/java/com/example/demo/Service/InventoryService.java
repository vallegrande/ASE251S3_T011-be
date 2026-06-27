package com.example.demo.Service;

import com.example.demo.Repository.InventoryRepository;
import com.example.demo.Repository.ProductRepository;
import com.example.demo.Repository.StoreRepository;
import com.example.demo.dto.InventoryRequestDto;
import com.example.demo.model.Inventory;
import com.example.demo.model.Product;
import com.example.demo.model.Store;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;

    @Transactional
    public Inventory registerStock(InventoryRequestDto dto) {
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        Store store = storeRepository.findById(dto.getStoreId())
                .orElseThrow(() -> new RuntimeException("Tienda no encontrada"));

        Optional<Inventory> existingInventory = inventoryRepository.findByProductIdAndStoreId(dto.getProductId(), dto.getStoreId());

        Inventory inventory;
        if (existingInventory.isPresent()) {
            inventory = existingInventory.get();
            inventory.setCurrentStock(dto.getCurrentStock());
        } else {
            inventory = new Inventory();
            inventory.setProduct(product);
            inventory.setStore(store);
            inventory.setCurrentStock(dto.getCurrentStock());
        }

        if (dto.getMinimumStock() != null) {
            inventory.setMinimumStock(dto.getMinimumStock());
        }

        return inventoryRepository.save(inventory);
    }

    public List<Inventory> findByStore(Integer storeId) {
        return inventoryRepository.findByStoreId(storeId);
    }
    
    public List<Inventory> findAll() {
        return inventoryRepository.findAll();
    }
}
