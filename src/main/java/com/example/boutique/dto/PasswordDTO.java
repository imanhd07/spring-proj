package com.example.boutique.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PasswordDTO {

    @NotBlank(message = "L'ancien mot de passe est obligatoire")
    private String ancienPassword;

    @NotBlank(message = "Le nouveau mot de passe est obligatoire")
    @Size(min = 6, message = "Minimum 6 caractères")
    private String nouveauPassword;

    @NotBlank(message = "La confirmation est obligatoire")
    private String confirmPassword;
}