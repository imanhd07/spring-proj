package com.example.boutique.repository;

import com.example.boutique.model.Vente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface VenteRepository extends JpaRepository<Vente, Long> {

    List<Vente> findByDateVente(LocalDate date);

    @Query("SELECT SUM(v.montantTotal) FROM Vente v WHERE v.dateVente = :date")
    Double getTotalVentesParDate(LocalDate date);

    @Query("SELECT COUNT(v) FROM Vente v WHERE v.dateVente = :date")
    Long getNombreVentesParDate(LocalDate date);
    Vente findTopByOrderByIdDesc();
}