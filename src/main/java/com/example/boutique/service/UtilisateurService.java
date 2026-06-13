package com.example.boutique.service;

import com.example.boutique.dto.UtilisateurDTO;
import com.example.boutique.model.Utilisateur;
import com.example.boutique.repository.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Utilisateur> findAll() {
        return utilisateurRepository.findAll()
                .stream()
                .sorted((a, b) -> {
                    if (a.getRole().equals("GERANT")) return -1;
                    if (b.getRole().equals("GERANT")) return 1;
                    return 0;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    public boolean aucunGerantExiste() {
        return utilisateurRepository.findAll()
                .stream()
                .noneMatch(u -> u.getRole().equals("GERANT"));
    }

    public boolean usernameExiste(String username) {
        return utilisateurRepository.findByUsername(username).isPresent();
    }

    public void creerDepuisDTO(UtilisateurDTO dto) {
        Utilisateur u = new Utilisateur();
        u.setUsername(dto.getUsername());
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setRole(dto.getRole());
        utilisateurRepository.save(u);
    }

    public void supprimer(Long id) {
        utilisateurRepository.deleteById(id);
    }
    public Utilisateur findById(Long id) {
        return utilisateurRepository.findById(id).orElseThrow();
    }
    public Utilisateur findByUsername(String username) {
        return utilisateurRepository.findByUsername(username).orElseThrow();
    }

    public boolean verifierPassword(String username, String ancienPassword) {
        Utilisateur u = findByUsername(username);
        return passwordEncoder.matches(ancienPassword, u.getPassword());
    }

    public void changerPassword(String username, String nouveauPassword) {
        Utilisateur u = findByUsername(username);
        u.setPassword(passwordEncoder.encode(nouveauPassword));
        utilisateurRepository.save(u);
    }
}