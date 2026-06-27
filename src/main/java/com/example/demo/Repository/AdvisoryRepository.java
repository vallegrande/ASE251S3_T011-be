package com.example.demo.Repository;

import com.example.demo.model.Advisory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdvisoryRepository extends JpaRepository<Advisory, Integer> {
}
