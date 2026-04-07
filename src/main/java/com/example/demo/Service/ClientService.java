package com.example.demo.Service;


import com.example.demo.model.Client;
import com.example.demo.Repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientService {

    @Autowired
    private ClientRepository repository;

    public List<Client> listarTodos() {
        return repository.findAll();
    }

    public List<Client> listarActivos() {
        return repository.findByStatus(true);
    }

    public Client buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    }

    @Transactional
    public Client crear(Client client) {
        return repository.save(client);
    }

    @Transactional
    public Client actualizar(Long id, Client clientActualizado) {
        Client client = buscarPorId(id);
        
        client.setName(clientActualizado.getName());
        client.setLastname(clientActualizado.getLastname());
        client.setDocType(clientActualizado.getDocType());
        client.setDocNumber(clientActualizado.getDocNumber());
        client.setEmail(clientActualizado.getEmail());
        client.setPhone(clientActualizado.getPhone());

        return repository.save(client);
    }

    @Transactional
    public void eliminarLogico(Long id) {
        Client client = buscarPorId(id);
        client.setStatus(false);
        repository.save(client);
    }

    @Transactional
    public void restaurar(Long id) {
        Client client = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        client.setStatus(true);
        repository.save(client);
    }
}