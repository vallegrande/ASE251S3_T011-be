package com.example.demo.Repository;

import com.example.demo.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {

    @Query("SELECT p FROM Person p WHERE p.deletedAt IS NULL")
    List<Person> findAllActive();

    Optional<Person> findByDocNumber(String docNumber);

    Optional<Person> findByEmail(String email);
}