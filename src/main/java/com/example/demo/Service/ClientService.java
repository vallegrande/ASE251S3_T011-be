package com.example.demo.Service;


import com.example.demo.model.Client;
import com.example.demo.Repository.ClientRepository;
import com.example.demo.dto.ClientResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClientService {

    @Autowired
    private ClientRepository repository;

    // ============ MÉTODO PARA CONVERTIR A DTO ============
    private ClientResponseDTO convertToDTO(Client client) {
        ClientResponseDTO dto = new ClientResponseDTO();
        dto.setIdClient(client.getIdClient());
        dto.setName(client.getName());
        dto.setLastname(client.getLastname());
        dto.setDocType(client.getDocType());
        dto.setDocNumber(client.getDocNumber());
        dto.setEmail(client.getEmail());
        dto.setPhone(client.getPhone());
        dto.setStatus(client.getStatus());
        dto.setCreatedAt(client.getCreatedAt());
        dto.setUpdatedAt(client.getUpdatedAt());
        dto.setDeletedAt(client.getDeletedAt());
        dto.setRestoredAt(client.getRestoredAt());
        return dto;
    }
    // ===================================================

    public List<ClientResponseDTO> listarTodos() {
        return repository.findAllNotDeleted()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ClientResponseDTO> listarActivos() {
        return repository.findAllActiveNotDeleted()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Client buscarPorId(Long id) {
        return repository.findByIdNotDeleted(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
    }

    public ClientResponseDTO buscarPorIdDTO(Long id) {
        Client client = buscarPorId(id);
        return convertToDTO(client);
    }

    @Transactional
    public ClientResponseDTO crear(Client client) {
        Client savedClient = repository.save(client);
        return convertToDTO(savedClient);
    }

    @Transactional
    public ClientResponseDTO actualizar(Long id, Client clientActualizado) {
        Client client = buscarPorId(id);
        
        client.setName(clientActualizado.getName());
        client.setLastname(clientActualizado.getLastname());
        client.setDocType(clientActualizado.getDocType());
        client.setDocNumber(clientActualizado.getDocNumber());
        client.setEmail(clientActualizado.getEmail());
        client.setPhone(clientActualizado.getPhone());

        Client updated = repository.save(client);
        return convertToDTO(updated);
    }

    @Transactional
    public ClientResponseDTO eliminarLogico(Long id) {
        Client client = buscarPorId(id);
        client.setStatus(false);
        client.setDeletedAt(LocalDateTime.now());
        client.setRestoredAt(null);
        Client deleted = repository.save(client);
        return convertToDTO(deleted);
    }

    @Transactional
    public ClientResponseDTO restaurar(Long id) {
        Client client = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        client.setStatus(true);
        client.setDeletedAt(null);
        client.setRestoredAt(LocalDateTime.now());
        Client restored = repository.save(client);
        return convertToDTO(restored);
    }
}