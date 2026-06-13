package com.example.boutique.service;

import com.example.boutique.dto.ClientDTO;
import com.example.boutique.model.Client;
import com.example.boutique.repository.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public Client findById(Long id) {
        return clientRepository.findById(id).orElseThrow();
    }

    public void saveFromDTO(ClientDTO dto) {
        Client client;
        if (dto.getId() != null) {
            client = clientRepository.findById(dto.getId()).orElseThrow();
        } else {
            client = new Client();
        }
        client.setNom(dto.getNom());
        client.setTelephone(dto.getTelephone());
        client.setAdresse(dto.getAdresse());
        clientRepository.save(client);
    }

    public ClientDTO toDTO(Client client) {
        ClientDTO dto = new ClientDTO();
        dto.setId(client.getId());
        dto.setNom(client.getNom());
        dto.setTelephone(client.getTelephone());
        dto.setAdresse(client.getAdresse());
        return dto;
    }

    // conservée pour DataInitializer
    public void save(Client client) {
        clientRepository.save(client);
    }

    public void delete(Long id) {
        clientRepository.deleteById(id);
    }
}