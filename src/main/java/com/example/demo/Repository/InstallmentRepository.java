package com.example.demo.Repository;

import com.example.demo.model.Installment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InstallmentRepository extends JpaRepository<Installment, Integer> {
    List<Installment> findByPaymentId(Integer paymentId);
}
