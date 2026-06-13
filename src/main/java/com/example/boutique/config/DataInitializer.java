package com.example.boutique.config;

import com.example.boutique.model.*;
import com.example.boutique.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategorieRepository categorieRepository;
    private final ArticleRepository articleRepository;
    private final StockRepository stockRepository;
    private final ClientRepository clientRepository;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
                           PasswordEncoder passwordEncoder,
                           CategorieRepository categorieRepository,
                           ArticleRepository articleRepository,
                           StockRepository stockRepository,
                           ClientRepository clientRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.categorieRepository = categorieRepository;
        this.articleRepository = articleRepository;
        this.stockRepository = stockRepository;
        this.clientRepository = clientRepository;
    }

    @Override
    public void run(String... args) {

        // ===== CATEGORIES =====
        if (categorieRepository.count() == 0) {

            Categorie robes = new Categorie();
            robes.setNom("Robes");
            categorieRepository.save(robes);

            Categorie pantalons = new Categorie();
            pantalons.setNom("Pantalons");
            categorieRepository.save(pantalons);

            Categorie chemises = new Categorie();
            chemises.setNom("Chemises");
            categorieRepository.save(chemises);

            Categorie vestes = new Categorie();
            vestes.setNom("Vestes");
            categorieRepository.save(vestes);

            creerArticle("Robe Élégante Rouge", "M", "Rouge", 1500.0, robes, 20);
            creerArticle("Robe Soirée Noire", "L", "Noir", 2200.0, robes, 3);
            creerArticle("Robe Casual Bleue", "S", "Bleu", 900.0, robes, 15);
            creerArticle("Pantalon Classique Noir", "L", "Noir", 800.0, pantalons, 25);
            creerArticle("Pantalon Jean Bleu", "M", "Bleu", 1200.0, pantalons, 4);
            creerArticle("Pantalon Beige", "XL", "Beige", 750.0, pantalons, 10);
            creerArticle("Chemise Blanche", "M", "Blanc", 600.0, chemises, 30);
            creerArticle("Chemise à Carreaux", "L", "Multicolore", 700.0, chemises, 2);
            creerArticle("Chemise Rose", "S", "Rose", 550.0, chemises, 18);
            creerArticle("Veste Formelle Noire", "L", "Noir", 3500.0, vestes, 8);
            creerArticle("Veste Casual Grise", "M", "Gris", 2800.0, vestes, 5);
        }

        // ===== CLIENTS =====
        if (clientRepository.count() == 0) {
            creerClient("Fatima Mint Ahmed", "22345678", "Tevragh Zeina, Nouakchott");
            creerClient("Mariem Bint Salem", "36789012", "Ksar, Nouakchott");
            creerClient("Aicha Mint Mohamed", "44123456", "Dar Naim, Nouakchott");
            creerClient("Zeinabou Bint Cheikh", "29876543", "Arafat, Nouakchott");
            creerClient("Khady Mint Sidi", "31234567", "El Mina, Nouakchott");
        }
    }

    private void creerArticle(String nom, String taille, String couleur,
                              Double prix, Categorie categorie, int quantite) {
        Article article = new Article();
        article.setNom(nom);
        article.setTaille(taille);
        article.setCouleur(couleur);
        article.setPrix(prix);
        article.setCategorie(categorie);
        Article saved = articleRepository.save(article);
        Stock stock = new Stock();
        stock.setArticle(saved);
        stock.setQuantite(quantite);
        stock.setSeuilAlerte(5);
        stockRepository.save(stock);
    }

    private void creerClient(String nom, String telephone, String adresse) {
        Client client = new Client();
        client.setNom(nom);
        client.setTelephone(telephone);
        client.setAdresse(adresse);
        clientRepository.save(client);
    }
}