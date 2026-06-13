package com.example.boutique.controller;

import com.example.boutique.dto.ArticleDTO;
import com.example.boutique.service.ArticleService;
import com.example.boutique.service.CategorieService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.example.boutique.model.Article;
import java.util.List;
@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final CategorieService categorieService;

    public ArticleController(ArticleService articleService,
                             CategorieService categorieService) {
        this.articleService = articleService;
        this.categorieService = categorieService;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String nom,
                       @RequestParam(required = false) String taille,
                       @RequestParam(required = false) String couleur,
                       @RequestParam(required = false) Long categorieId,
                       @RequestParam(defaultValue = "0") int page) {

        if (nom != null && nom.isBlank()) nom = null;
        if (taille != null && taille.isBlank()) taille = null;
        if (couleur != null && couleur.isBlank()) couleur = null;

        int size = 5;
        List<Article> tous = articleService.search(nom, taille, couleur, categorieId);

        int totalPages = (int) Math.ceil((double) tous.size() / size);
        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, tous.size());
        List<Article> articles = tous.subList(fromIndex, toIndex);

        model.addAttribute("articles", articles);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("categories", categorieService.findAll());
        model.addAttribute("nom", nom);
        model.addAttribute("taille", taille);
        model.addAttribute("couleur", couleur);
        model.addAttribute("categorieId", categorieId);
        return "articles/list";
    }


    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("articleDTO", new ArticleDTO());
        model.addAttribute("categories", categorieService.findAll());
        return "articles/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("articleDTO", articleService.toDTO(articleService.findById(id)));
        model.addAttribute("categories", categorieService.findAll());
        return "articles/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("articleDTO") ArticleDTO dto,
                       BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categorieService.findAll());
            return "articles/form";
        }
        articleService.saveFromDTO(dto);
        return "redirect:/articles";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        articleService.delete(id);
        return "redirect:/articles";
    }
}