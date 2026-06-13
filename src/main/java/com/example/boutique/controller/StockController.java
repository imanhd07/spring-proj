package com.example.boutique.controller;

import com.example.boutique.model.Stock;
import com.example.boutique.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

@Controller
@RequestMapping("/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("stocks", stockService.findAll());
        return "stock/list";
    }

    @GetMapping("/alertes")
    public String alertes(Model model) {
        model.addAttribute("stocks", stockService.findStocksBas());
        return "stock/alertes";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("stock", stockService.findById(id));
        return "stock/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Stock stock, BindingResult result) {
        if (result.hasErrors()) {
            return "stock/form";
        }
        stockService.save(stock);
        return "redirect:/stock";
    }

    @PostMapping("/reapprovisionner/{id}")
    public String reapprovisionner(@PathVariable Long id,
                                   @RequestParam Integer quantite) {
        Stock stock = stockService.findById(id);
        stock.setQuantite(stock.getQuantite() + quantite);
        stockService.save(stock);
        return "redirect:/stock/alertes";
    }
}