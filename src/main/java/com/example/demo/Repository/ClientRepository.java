package com.example.demo.Repository;

import com.example.demo.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByStatus(Boolean status);

    // Consultas que respetan la auditoría de eliminación lógica
    @Query("SELECT c FROM Client c WHERE c.deletedAt IS NULL")
    List<Client> findAllNotDeleted();

    @Query("SELECT c FROM Client c WHERE c.status = true AND c.deletedAt IS NULL")
    List<Client> findAllActiveNotDeleted();

    @Query("SELECT c FROM Client c WHERE c.idClient = ?1 AND c.deletedAt IS NULL")
    Optional<Client> findByIdNotDeleted(Long id);

    @Query("SELECT c FROM Client c WHERE c.deletedAt IS NOT NULL")
    List<Client> findAllDeleted();
}