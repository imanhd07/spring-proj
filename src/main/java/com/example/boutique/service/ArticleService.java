package com.example.boutique.service;

import com.example.boutique.dto.ArticleDTO;
import com.example.boutique.model.Article;
import com.example.boutique.model.Categorie;
import com.example.boutique.model.Stock;
import com.example.boutique.repository.ArticleRepository;
import com.example.boutique.repository.CategorieRepository;
import com.example.boutique.repository.StockRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final StockRepository stockRepository;
    private final CategorieRepository categorieRepository;

    public ArticleService(ArticleRepository articleRepository,
                          StockRepository stockRepository,
                          CategorieRepository categorieRepository) {
        this.articleRepository = articleRepository;
        this.stockRepository = stockRepository;
        this.categorieRepository = categorieRepository;
    }

    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    public Article findById(Long id) {
        return articleRepository.findById(id).orElseThrow();
    }

    public void saveFromDTO(ArticleDTO dto) {
        Article article;
        if (dto.getId() != null) {
            article = articleRepository.findById(dto.getId()).orElseThrow();
        } else {
            article = new Article();
        }
        Categorie categorie = categorieRepository.findById(dto.getCategorieId())
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));
        article.setNom(dto.getNom());
        article.setTaille(dto.getTaille());
        article.setCouleur(dto.getCouleur());
        article.setPrix(dto.getPrix());
        article.setCategorie(categorie);
        Article saved = articleRepository.save(article);

        if (dto.getId() == null) {
            Stock stock = new Stock();
            stock.setArticle(saved);
            stock.setQuantite(dto.getQuantiteInitiale() != null ? dto.getQuantiteInitiale() : 0);
            stock.setSeuilAlerte(5);
            stockRepository.save(stock);
        }
    }

    public ArticleDTO toDTO(Article article) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(article.getId());
        dto.setNom(article.getNom());
        dto.setTaille(article.getTaille());
        dto.setCouleur(article.getCouleur());
        dto.setPrix(article.getPrix());
        if (article.getCategorie() != null)
            dto.setCategorieId(article.getCategorie().getId());
        return dto;
    }

    // conservée pour DataInitializer
    public void save(Article article, Integer quantite) {
        Article saved = articleRepository.save(article);
        if (saved.getStock() == null) {
            Stock stock = new Stock();
            stock.setArticle(saved);
            stock.setQuantite(quantite);
            stock.setSeuilAlerte(5);
            stockRepository.save(stock);
        }
    }

    public void delete(Long id) {
        articleRepository.deleteById(id);
    }

    public List<Article> search(String nom, String taille, String couleur, Long categorieId) {
        if (nom != null && !nom.isEmpty())
            return articleRepository.findByNomContainingIgnoreCase(nom);
        if (taille != null && !taille.isEmpty())
            return articleRepository.findByTaille(taille);
        if (couleur != null && !couleur.isEmpty())
            return articleRepository.findByCouleurContainingIgnoreCase(couleur);
        if (categorieId != null)
            return articleRepository.findByCategorieId(categorieId);
        return articleRepository.findAll();
    }
}