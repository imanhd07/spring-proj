package com.example.boutique.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CategorieDTO {
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;
}