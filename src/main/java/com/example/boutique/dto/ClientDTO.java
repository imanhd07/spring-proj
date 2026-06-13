package com.example.boutique.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ClientDTO {
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(regexp = "^(2|3|4)[0-9]{7}$",
            message = "Numéro invalide ")
    private String telephone;

    @NotBlank(message = "L'adresse est obligatoire")
    private String adresse;
}