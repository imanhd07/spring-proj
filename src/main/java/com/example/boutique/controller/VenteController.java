package com.example.boutique.controller;

import com.example.boutique.dto.VenteDTO;
import com.example.boutique.service.ArticleService;
import com.example.boutique.service.ClientService;
import com.example.boutique.service.VenteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/ventes")
public class VenteController {

    private final VenteService venteService;
    private final ArticleService articleService;
    private final ClientService clientService;

    public VenteController(VenteService venteService,
                           ArticleService articleService,
                           ClientService clientService) {
        this.venteService = venteService;
        this.articleService = articleService;
        this.clientService = clientService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("ventes", venteService.findAll());
        return "ventes/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("venteDTO", new VenteDTO());
        model.addAttribute("articles", articleService.findAll());
        model.addAttribute("clients", clientService.findAll());
        return "ventes/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("venteDTO") VenteDTO dto,
                       BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("articles", articleService.findAll());
            model.addAttribute("clients", clientService.findAll());
            return "ventes/form";
        }
        try {
            venteService.enregistrerVente(dto.getArticleId(), dto.getClientId(), dto.getQuantite());
        } catch (RuntimeException e) {
            model.addAttribute("erreur", e.getMessage());
            model.addAttribute("articles", articleService.findAll());
            model.addAttribute("clients", clientService.findAll());
            return "ventes/form";
        }
        return "redirect:/ventes?success="+venteService.getDerniereVenteId();
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        venteService.delete(id);
        return "redirect:/ventes";
    }
    @GetMapping("/facture/{id}")
    public void genererFacture(@PathVariable Long id,
                               jakarta.servlet.http.HttpServletResponse response) throws Exception {
        com.example.boutique.model.Vente vente = venteService.findById(id);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "inline; filename=facture-" + id + ".pdf");

        com.itextpdf.text.Document document =
                new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4);
        com.itextpdf.text.pdf.PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // ===== COULEURS =====
        com.itextpdf.text.BaseColor rouge =
                new com.itextpdf.text.BaseColor(233, 69, 96);
        com.itextpdf.text.BaseColor dark =
                new com.itextpdf.text.BaseColor(26, 26, 46);
        com.itextpdf.text.BaseColor gris =
                new com.itextpdf.text.BaseColor(248, 245, 240);

        // ===== FONTS =====
        com.itextpdf.text.Font fontTitre =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA, 24,
                        com.itextpdf.text.Font.BOLD,
                        com.itextpdf.text.BaseColor.WHITE);
        com.itextpdf.text.Font fontSousTitre =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
                        com.itextpdf.text.Font.NORMAL,
                        com.itextpdf.text.BaseColor.WHITE);
        com.itextpdf.text.Font fontLabel =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
                        com.itextpdf.text.Font.BOLD, dark);
        com.itextpdf.text.Font fontValeur =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
                        com.itextpdf.text.Font.NORMAL, dark);
        com.itextpdf.text.Font fontTableHeader =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA, 10,
                        com.itextpdf.text.Font.BOLD,
                        com.itextpdf.text.BaseColor.WHITE);
        com.itextpdf.text.Font fontTotal =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA, 14,
                        com.itextpdf.text.Font.BOLD, rouge);

        // ===== HEADER =====
        com.itextpdf.text.pdf.PdfPTable header =
                new com.itextpdf.text.pdf.PdfPTable(1);
        header.setWidthPercentage(100);
        com.itextpdf.text.pdf.PdfPCell headerCell =
                new com.itextpdf.text.pdf.PdfPCell();
        headerCell.setBackgroundColor(dark);
        headerCell.setPadding(20);
        headerCell.setBorder(0);
        com.itextpdf.text.Paragraph titreP =
                new com.itextpdf.text.Paragraph(
                        "\uD83D\uDED2  Boutique Élégance\n", fontTitre);
        titreP.add(new com.itextpdf.text.Phrase(
                "Système de Gestion — Nouakchott, Mauritanie", fontSousTitre));
        headerCell.addElement(titreP);
        header.addCell(headerCell);
        document.add(header);

        document.add(com.itextpdf.text.Chunk.NEWLINE);

        // ===== TITRE FACTURE =====
        com.itextpdf.text.pdf.PdfPTable titreFacture =
                new com.itextpdf.text.pdf.PdfPTable(1);
        titreFacture.setWidthPercentage(100);
        com.itextpdf.text.pdf.PdfPCell titreCell =
                new com.itextpdf.text.pdf.PdfPCell();
        titreCell.setBackgroundColor(rouge);
        titreCell.setPadding(10);
        titreCell.setBorder(0);
        com.itextpdf.text.Font fontFactureTitre =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA, 14,
                        com.itextpdf.text.Font.BOLD,
                        com.itextpdf.text.BaseColor.WHITE);
        titreCell.addElement(new com.itextpdf.text.Paragraph(
                "FACTURE N° " + vente.getId(), fontFactureTitre));
        titreFacture.addCell(titreCell);
        document.add(titreFacture);

        document.add(com.itextpdf.text.Chunk.NEWLINE);

        // ===== INFOS CLIENT =====
        com.itextpdf.text.pdf.PdfPTable infoTable =
                new com.itextpdf.text.pdf.PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(15);

        // Client
        com.itextpdf.text.pdf.PdfPCell clientTitle =
                new com.itextpdf.text.pdf.PdfPCell(
                        new com.itextpdf.text.Phrase("INFORMATIONS CLIENT", fontLabel));
        clientTitle.setBackgroundColor(gris);
        clientTitle.setPadding(8);
        clientTitle.setBorder(0);
        infoTable.addCell(clientTitle);

        // Date
        com.itextpdf.text.pdf.PdfPCell dateTitle =
                new com.itextpdf.text.pdf.PdfPCell(
                        new com.itextpdf.text.Phrase("INFORMATIONS VENTE", fontLabel));
        dateTitle.setBackgroundColor(gris);
        dateTitle.setPadding(8);
        dateTitle.setBorder(0);
        infoTable.addCell(dateTitle);

        String clientInfo = vente.getClient() != null ?
                vente.getClient().getNom() + "\n" +
                        vente.getClient().getTelephone() + "\n" +
                        vente.getClient().getAdresse() : "---";

        com.itextpdf.text.pdf.PdfPCell clientCell =
                new com.itextpdf.text.pdf.PdfPCell(
                        new com.itextpdf.text.Phrase(clientInfo, fontValeur));
        clientCell.setPadding(8);
        clientCell.setBorder(0);
        infoTable.addCell(clientCell);

        String dateInfo = "Date : " +
                vente.getDateVente().toString() + "\n" +
                "Référence : #" + vente.getId();
        com.itextpdf.text.pdf.PdfPCell dateCell =
                new com.itextpdf.text.pdf.PdfPCell(
                        new com.itextpdf.text.Phrase(dateInfo, fontValeur));
        dateCell.setPadding(8);
        dateCell.setBorder(0);
        infoTable.addCell(dateCell);

        document.add(infoTable);

        // ===== TABLEAU ARTICLES =====
        com.itextpdf.text.pdf.PdfPTable table =
                new com.itextpdf.text.pdf.PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{4f, 1.5f, 2f, 2f});
        table.setSpacingAfter(20);

        String[] headers = {"Article", "Quantité", "Prix Unitaire", "Total"};
        for (String h : headers) {
            com.itextpdf.text.pdf.PdfPCell cell =
                    new com.itextpdf.text.pdf.PdfPCell(
                            new com.itextpdf.text.Phrase(h, fontTableHeader));
            cell.setBackgroundColor(dark);
            cell.setPadding(10);
            cell.setBorder(0);
            table.addCell(cell);
        }

        // Row
        String[] values = {
                vente.getArticle().getNom() + " (" +
                        vente.getArticle().getTaille() + " — " +
                        vente.getArticle().getCouleur() + ")",
                String.valueOf(vente.getQuantite()),
                vente.getArticle().getPrix() + " MRU",
                vente.getMontantTotal() + " MRU"
        };
        for (int i = 0; i < values.length; i++) {
            com.itextpdf.text.pdf.PdfPCell cell =
                    new com.itextpdf.text.pdf.PdfPCell(
                            new com.itextpdf.text.Phrase(values[i], fontValeur));
            cell.setPadding(10);
            cell.setBorder(0);
            if (i == values.length - 1) {
                cell.setBackgroundColor(gris);
            }
            table.addCell(cell);
        }
        document.add(table);

        // ===== TOTAL =====
        com.itextpdf.text.pdf.PdfPTable totalTable =
                new com.itextpdf.text.pdf.PdfPTable(2);
        totalTable.setWidthPercentage(50);
        totalTable.setHorizontalAlignment(
                com.itextpdf.text.Element.ALIGN_RIGHT);

        com.itextpdf.text.pdf.PdfPCell totalLabel =
                new com.itextpdf.text.pdf.PdfPCell(
                        new com.itextpdf.text.Phrase("MONTANT TOTAL", fontLabel));
        totalLabel.setPadding(12);
        totalLabel.setBorder(0);
        totalLabel.setBackgroundColor(gris);
        totalTable.addCell(totalLabel);

        com.itextpdf.text.pdf.PdfPCell totalValue =
                new com.itextpdf.text.pdf.PdfPCell(
                        new com.itextpdf.text.Phrase(
                                vente.getMontantTotal() + " MRU", fontTotal));
        totalValue.setPadding(12);
        totalValue.setBorder(0);
        totalValue.setBackgroundColor(gris);
        totalTable.addCell(totalValue);
        document.add(totalTable);

        // ===== FOOTER =====
        document.add(com.itextpdf.text.Chunk.NEWLINE);
        document.add(com.itextpdf.text.Chunk.NEWLINE);
        com.itextpdf.text.Font fontFooter =
                new com.itextpdf.text.Font(
                        com.itextpdf.text.Font.FontFamily.HELVETICA, 9,
                        com.itextpdf.text.Font.ITALIC,
                        new com.itextpdf.text.BaseColor(150, 150, 150));
        com.itextpdf.text.Paragraph footer =
                new com.itextpdf.text.Paragraph(
                        "Merci pour votre confiance — Boutique Élégance, Nouakchott",
                        fontFooter);
        footer.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }
}