package com.example.demo.Service;

import com.example.demo.Repository.CustomerRepository;
import com.example.demo.Repository.PersonRepository;
import com.example.demo.dto.CustomerRegistrationDto;
import com.example.demo.model.Customer;
import com.example.demo.model.Person;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PersonRepository personRepository;

    @Transactional
    public Customer registerCustomer(CustomerRegistrationDto dto) {
        // Crear Person
        Person person = new Person();
        person.setFirstName(dto.getFirstName());
        person.setLastName(dto.getLastName());
        person.setDocType(dto.getDocType());
        person.setDocNumber(dto.getDocNumber());
        person.setEmail(dto.getEmail());
        person.setPhone(dto.getPhone());
        person.setAddress(dto.getAddress());
        person.setRegistrationDate(dto.getRegistrationDate() != null ? dto.getRegistrationDate() : LocalDateTime.now());
        person.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);

        person = personRepository.save(person);

        // Crear Customer
        Customer customer = new Customer();
        customer.setPerson(person);
        customer.setCustomerCode(dto.getCustomerCode());
        customer.setTotalVisits(dto.getTotalVisits() != null ? dto.getTotalVisits() : 0);
        customer.setLastPurchaseDate(dto.getLastPurchaseDate());
        customer.setCustomerSince(dto.getCustomerSince() != null ? dto.getCustomerSince() : LocalDateTime.now());
        customer.setNotes(dto.getNotes());

        return customerRepository.save(customer);
    }

    public List<Customer> findAllActive() {
        return customerRepository.findAllActive();
    }

    public Optional<Customer> findById(Long id) {
        return customerRepository.findByIdWithPerson(id);
    }

    @Transactional
    public Customer updateCustomer(Long id, CustomerRegistrationDto dto) {
        Optional<Customer> optionalCustomer = customerRepository.findByIdWithPerson(id);
        if (optionalCustomer.isEmpty()) {
            throw new RuntimeException("Customer not found");
        }

        Customer customer = optionalCustomer.get();
        Person person = customer.getPerson();

        // Actualizar Person
        person.setFirstName(dto.getFirstName());
        person.setLastName(dto.getLastName());
        person.setDocType(dto.getDocType());
        person.setDocNumber(dto.getDocNumber());
        person.setEmail(dto.getEmail());
        person.setPhone(dto.getPhone());
        person.setAddress(dto.getAddress());
        person.setRegistrationDate(dto.getRegistrationDate());
        person.setIsActive(dto.getIsActive());

        personRepository.save(person);

        // Actualizar Customer
        customer.setCustomerCode(dto.getCustomerCode());
        customer.setTotalVisits(dto.getTotalVisits());
        customer.setLastPurchaseDate(dto.getLastPurchaseDate());
        customer.setCustomerSince(dto.getCustomerSince());
        customer.setNotes(dto.getNotes());

        return customerRepository.save(customer);
    }

    @Transactional
    public void deleteLogical(Long id) {
        Optional<Customer> optionalCustomer = customerRepository.findById(id);
        if (optionalCustomer.isEmpty()) {
            throw new RuntimeException("Customer not found");
        }

        Customer customer = optionalCustomer.get();
        customer.setDeletedAt(LocalDateTime.now());
        customerRepository.save(customer);

        // También marcar Person como deleted si es necesario
        Person person = customer.getPerson();
        person.setDeletedAt(LocalDateTime.now());
        personRepository.save(person);
    }

    @Transactional
    public void restore(Long id) {
        Optional<Customer> optionalCustomer = customerRepository.findById(id);
        if (optionalCustomer.isEmpty()) {
            throw new RuntimeException("Customer not found");
        }

        Customer customer = optionalCustomer.get();
        customer.setDeletedAt(null);
        customer.setRestoredAt(LocalDateTime.now());
        customerRepository.save(customer);

        Person person = customer.getPerson();
        person.setDeletedAt(null);
        person.setRestoredAt(LocalDateTime.now());
        personRepository.save(person);
    }
}