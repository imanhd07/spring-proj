package com.example.boutique.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import jakarta.validation.constraints.Pattern;
@Entity
@Data
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le téléphone est obligatoire")
    @Pattern(
            regexp = "^(2|3|4)[0-9]{7}$",
            message = "Numéro invalide"
    )
    private String telephone;


    @NotBlank(message = "L'adresse est obligatoire")
    private String adresse;

}