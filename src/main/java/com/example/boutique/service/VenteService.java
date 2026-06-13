package com.example.boutique.service;

import com.example.boutique.model.Article;
import com.example.boutique.model.Client;
import com.example.boutique.model.Stock;
import com.example.boutique.model.Vente;
import com.example.boutique.repository.ArticleRepository;
import com.example.boutique.repository.ClientRepository;
import com.example.boutique.repository.StockRepository;
import com.example.boutique.repository.VenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class VenteService {

    private final VenteRepository venteRepository;
    private final ArticleRepository articleRepository;
    private final StockRepository stockRepository;
    private final ClientRepository clientRepository;

    public VenteService(VenteRepository venteRepository,
                        ArticleRepository articleRepository,
                        StockRepository stockRepository,
                        ClientRepository clientRepository) {

        this.venteRepository = venteRepository;
        this.articleRepository = articleRepository;
        this.stockRepository = stockRepository;
        this.clientRepository = clientRepository;
    }

    public List<Vente> findAll() {
        return venteRepository.findAll();
    }

    public void enregistrerVente(Long articleId, Long clientId, Integer quantite) {

        Article article = articleRepository.findById(articleId)
                .orElseThrow();

        Client client = clientRepository.findById(clientId)
                .orElseThrow();

        Stock stock = article.getStock();

        if (stock == null) {
            throw new RuntimeException("Stock introuvable pour cet article !");
        }

        if (stock.getQuantite() < quantite) {
            throw new RuntimeException("Stock insuffisant !");
        }

        stock.setQuantite(stock.getQuantite() - quantite);
        stockRepository.save(stock);

        Vente vente = new Vente();

        vente.setArticle(article);
        vente.setClient(client);
        vente.setQuantite(quantite);
        vente.setMontantTotal(article.getPrix() * quantite);
        vente.setDateVente(LocalDate.now());

        venteRepository.save(vente);

    }
    @Transactional
    public void delete(Long id) {
        Vente vente = venteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vente introuvable"));

        Stock stock = vente.getArticle().getStock();

        stock.setQuantite(stock.getQuantite() + vente.getQuantite());

        stockRepository.save(stock);

        venteRepository.delete(vente);
    }
    public Double getTotalAujourdhui() {

        Double total =
                venteRepository.getTotalVentesParDate(LocalDate.now());

        return total != null ? total : 0.0;
    }

    public Long getNombreAujourdhui() {

        Long count =
                venteRepository.getNombreVentesParDate(LocalDate.now());

        return count != null ? count : 0L;
    }

    public List<Vente> getVentesAujourdhui() {
        return venteRepository.findByDateVente(LocalDate.now());
    }
    public Vente findById(Long id) {
        return venteRepository.findById(id).orElseThrow();
    }
    public Long getDerniereVenteId() {
        Vente v = venteRepository.findTopByOrderByIdDesc();
        return v != null ? v.getId() : null;
    }
}
