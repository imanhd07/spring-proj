package com.example.boutique.repository;

import com.example.boutique.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    
    List<Article> findByNomContainingIgnoreCase(String nom);
    List<Article> findByTaille(String taille);
    List<Article> findByCouleurContainingIgnoreCase(String couleur);
    List<Article> findByCategorieId(Long categorieId);
    @Query("""
    SELECT a FROM Article a
    WHERE (:nom IS NULL OR LOWER(a.nom) LIKE LOWER(CONCAT('%', :nom, '%')))
    AND (:taille IS NULL OR a.taille = :taille)
    AND (:couleur IS NULL OR LOWER(a.couleur) LIKE LOWER(CONCAT('%', :couleur, '%')))
    AND (:categorie IS NULL OR a.categorie.id = :categorie)
    """)
    List<Article> rechercher(
            @Param("nom") String nom,
            @Param("taille") String taille,
            @Param("couleur") String couleur,
            @Param("categorie") Long categorie);
}