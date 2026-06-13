package com.example.boutique.controller;

import com.example.boutique.dto.ClientDTO;
import com.example.boutique.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("clients", clientService.findAll());
        return "clients/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("clientDTO", new ClientDTO());
        return "clients/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("clientDTO", clientService.toDTO(clientService.findById(id)));
        return "clients/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("clientDTO") ClientDTO dto,
                       BindingResult result) {
        if (result.hasErrors()) return "clients/form";
        clientService.saveFromDTO(dto);
        return "redirect:/clients";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        clientService.delete(id);
        return "redirect:/clients";
    }
}