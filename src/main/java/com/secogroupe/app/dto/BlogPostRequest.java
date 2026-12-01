package com.secogroupe.app.dto;

import java.util.Set;

import com.secogroupe.app.entity.BlogStatus;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BlogPostRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    /** Slug optionnel : généré depuis le titre s'il est absent. */
    private String slug;

    private String excerpt;

    private String content;

    /** URL de l'image de couverture. */
    private String coverImage;

    /** DRAFT par défaut si absent. */
    private BlogStatus status;

    /** Identifiant de l'employé auteur. */
    private Long authorId;

    private String category;

    private Set<String> tags;
}
