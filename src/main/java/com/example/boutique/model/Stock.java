package com.example.boutique.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.Data;
@Entity
@Data
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Min(value = 0, message = "La quantité doit être positive")
    private Integer quantite;
    private Integer seuilAlerte = 5;

    @OneToOne
    @JoinColumn(name = "article_id")
    private Article article;

    public boolean isStockBas() {
        return quantite != null && quantite <= seuilAlerte;
    }

    }