package com.example.boutique.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ArticleDTO {
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "La taille est obligatoire")
    private String taille;

    @NotBlank(message = "La couleur est obligatoire")
    private String couleur;

    @NotNull(message = "Le prix est obligatoire")
    @Positive(message = "Le prix doit être positif")
    private Double prix;

    @NotNull(message = "La catégorie est obligatoire")
    private Long categorieId;

    @Min(value = 0, message = "La quantité doit être positive")
    private Integer quantiteInitiale = 0;
}