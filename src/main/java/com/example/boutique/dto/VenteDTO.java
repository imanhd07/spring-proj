package com.example.boutique.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class VenteDTO {
    @NotNull(message = "L'article est obligatoire")
    private Long articleId;

    @NotNull(message = "Le client est obligatoire")
    private Long clientId;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être supérieure à zéro")
    private Integer quantite;
}