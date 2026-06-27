package com.example.demo.Repository;

import com.example.demo.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoreRepository extends JpaRepository<Store, Integer> {

    Optional<Store> findByName(String name);

    List<Store> findAll();
}
