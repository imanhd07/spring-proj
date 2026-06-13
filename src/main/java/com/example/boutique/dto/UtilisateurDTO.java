package com.example.boutique.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UtilisateurDTO {
    private Long id;

    @NotBlank(message = "Le nom d'utilisateur est obligatoire")
    @Size(min = 3, max = 20, message = "Entre 3 et 20 caractères")
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Minimum 6 caractères")
    private String password;

    @NotBlank(message = "Le rôle est obligatoire")
    private String role;
}