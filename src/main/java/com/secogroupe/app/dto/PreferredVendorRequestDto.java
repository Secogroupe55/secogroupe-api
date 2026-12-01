package com.secogroupe.app.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PreferredVendorRequestDto {

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom de l'entreprise doit contenir entre 2 et 100 caractères")
    private String businessName;

    @NotEmpty(message = "Au moins un type de service est obligatoire")
    private List<String> serviceTypes = new ArrayList<>();

    @NotEmpty(message = "Au moins un état est obligatoire")
    private List<String> states = new ArrayList<>();

    @NotBlank(message = "Les villes desservies sont obligatoires")
    @Size(min = 2, max = 500, message = "Les villes doivent contenir entre 2 et 500 caractères")
    private String cities;

    @NotBlank(message = "Le nom du contact est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom du contact doit contenir entre 2 et 100 caractères")
    private String contactName;

    @NotBlank(message = "L'email du contact est obligatoire")
    @Email(message = "Format d'email invalide")
    private String contactEmail;

    @NotBlank(message = "Le téléphone du contact est obligatoire")
    private String contactPhone;

    private String website;

    @Size(max = 1000, message = "Les notes ne peuvent pas dépasser 1000 caractères")
    private String additionalNotes;
}
