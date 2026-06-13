package com.example.boutique.service;

import com.example.boutique.model.Stock;
import com.example.boutique.repository.StockRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockService {

    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public List<Stock> findAll() {
        return stockRepository.findAll();
    }

    public List<Stock> findStocksBas() {
        return stockRepository.findByQuantiteLessThanEqual(5);
    }

    public Stock findById(Long id) {
        return stockRepository.findById(id).orElseThrow();
    }

    public void save(Stock stock) {
        stockRepository.save(stock);
    }
}