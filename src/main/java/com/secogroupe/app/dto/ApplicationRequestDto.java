package com.secogroupe.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplicationRequestDto {

    @NotBlank(message = "Le prénom est obligatoire")
    private String firstName;

    @NotBlank(message = "Le nom de famille est obligatoire")
    private String lastName;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le téléphone est obligatoire")
    private String phone;

    @NotBlank(message = "Le poste est obligatoire")
    private String position;

    @NotBlank(message = "La ville est obligatoire")
    private String city;

    @NotBlank(message = "L'adresse complète est obligatoire")
    private String fullAddress;

    @NotBlank(message = "L'expérience est obligatoire")
    private String experience;

    @NotBlank(message = "La langue est obligatoire")
    private String language;

    @NotBlank(message = "Le statut légal est obligatoire")
    private String legalStatus;

    @NotBlank(message = "Le sexe est obligatoire")
    private String sex;
}
