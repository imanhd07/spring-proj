package com.example.boutique.controller;

import com.example.boutique.dto.UtilisateurDTO;
import com.example.boutique.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.example.boutique.dto.PasswordDTO;
@Controller
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        if (!utilisateurService.aucunGerantExiste()) {
            return "redirect:/login";
        }
        UtilisateurDTO dto = new UtilisateurDTO();
        dto.setRole("GERANT");
        model.addAttribute("utilisateurDTO", dto);
        return "utilisateurs/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("utilisateurDTO") UtilisateurDTO dto,
                           BindingResult result) {
        if (!utilisateurService.aucunGerantExiste()) {
            return "redirect:/login";
        }
        if (result.hasErrors()) return "utilisateurs/register";
        if (utilisateurService.usernameExiste(dto.getUsername())) {
            result.rejectValue("username", "err", "Ce nom d'utilisateur existe déjà");
            return "utilisateurs/register";
        }
        dto.setRole("GERANT");
        utilisateurService.creerDepuisDTO(dto);
        return "redirect:/login?registered";
    }

    @GetMapping("/utilisateurs")
    public String list(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.findAll());
        return "utilisateurs/list";
    }

    @GetMapping("/utilisateurs/new")
    public String newForm(Model model) {
        model.addAttribute("utilisateurDTO", new UtilisateurDTO());
        return "utilisateurs/form";
    }

    @PostMapping("/utilisateurs/save")
    public String save(@Valid @ModelAttribute("utilisateurDTO") UtilisateurDTO dto,
                       BindingResult result) {
        if (result.hasErrors()) return "utilisateurs/form";
        if (utilisateurService.usernameExiste(dto.getUsername())) {
            result.rejectValue("username", "err", "Ce nom d'utilisateur existe déjà");
            return "utilisateurs/form";
        }
        dto.setRole("VENDEUR");
        utilisateurService.creerDepuisDTO(dto);
        return "redirect:/utilisateurs";
    }

    @GetMapping("/utilisateurs/delete/{id}")
    public String delete(@PathVariable Long id,
                         org.springframework.security.core.Authentication auth) {
        String currentUser = auth.getName();
        com.example.boutique.model.Utilisateur u =
                utilisateurService.findById(id);

        if (u.getUsername().equals(currentUser)) {
            return "redirect:/utilisateurs?error";
        }

        if (u.getRole().equals("GERANT")) {
            return "redirect:/utilisateurs?error";
        }
        utilisateurService.supprimer(id);
        return "redirect:/utilisateurs";
    }
    @GetMapping("/profil/password")
    public String passwordForm(Model model) {
        model.addAttribute("passwordDTO", new PasswordDTO());
        return "utilisateurs/password";
    }

    @PostMapping("/profil/password")
    public String changePassword(
            @Valid @ModelAttribute("passwordDTO") PasswordDTO dto,
            BindingResult result,
            org.springframework.security.core.Authentication auth,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("passwordDTO", dto);
            return "utilisateurs/password";
        }

        if (!dto.getNouveauPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "err",
                    "Les mots de passe ne correspondent pas");
            model.addAttribute("passwordDTO", dto);
            return "utilisateurs/password";
        }

        if (!utilisateurService.verifierPassword(auth.getName(),
                dto.getAncienPassword())) {
            result.rejectValue("ancienPassword", "err",
                    "Ancien mot de passe incorrect");
            model.addAttribute("passwordDTO", dto);
            return "utilisateurs/password";
        }

        utilisateurService.changerPassword(auth.getName(), dto.getNouveauPassword());
        return "redirect:/profil/password?success";
    }
}