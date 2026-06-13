package com.example.boutique.repository;

import com.example.boutique.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StockRepository extends JpaRepository<Stock, Long> {
    
    List<Stock> findByQuantiteLessThanEqual(Integer seuil);
}