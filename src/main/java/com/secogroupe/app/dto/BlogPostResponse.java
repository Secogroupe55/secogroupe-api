package com.secogroupe.app.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;

import com.secogroupe.app.entity.BlogStatus;

import lombok.Data;

@Data
public class BlogPostResponse {
    private Long id;
    private String title;
    private String slug;
    private String excerpt;
    private String content;
    private String coverImage;
    private BlogStatus status;
    private LocalDateTime publishedAt;

    private Long authorId;
    private String authorName;
    private String authorPhotoUrl;

    private String category;
    private Set<String> tags;

    private Instant createdAt;
    private Instant updatedAt;
}
