package com.example.boutique.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import jakarta.validation.constraints.Positive;
import lombok.Data;
@Entity
@Data
public class Vente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Positive(message = "La quantité doit être supérieure à zéro")
    private Integer quantite;
    private Double montantTotal;
    private LocalDate dateVente;

    @ManyToOne
    @JoinColumn(name = "article_id")
    private Article article;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

}