package com.example.boutique.controller;

import com.example.boutique.service.StockService;
import com.example.boutique.service.UtilisateurService;
import com.example.boutique.service.VenteService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final VenteService venteService;
    private final StockService stockService;
    private final UtilisateurService utilisateurService;

    public DashboardController(VenteService venteService,
                               StockService stockService,
                               UtilisateurService utilisateurService) {
        this.venteService = venteService;
        this.stockService = stockService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/")
    public String home(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        if (utilisateurService.aucunGerantExiste()) {
            return "redirect:/register";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        if (utilisateurService.aucunGerantExiste()) {
            return "redirect:/register";
        }
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalAujourdhui", venteService.getTotalAujourdhui());
        model.addAttribute("nombreVentes", venteService.getNombreAujourdhui());
        model.addAttribute("ventesAujourdhui", venteService.getVentesAujourdhui());
        model.addAttribute("stocksBas", stockService.findStocksBas());
        double chiffreAffaire = venteService.getVentesAujourdhui()
                .stream()
                .mapToDouble(v -> v.getMontantTotal())
                .sum();
        model.addAttribute("chiffreAffaire", chiffreAffaire);
        return "dashboard";
    }
}