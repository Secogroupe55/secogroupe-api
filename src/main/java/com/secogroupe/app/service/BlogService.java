package com.secogroupe.app.service;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.secogroupe.app.dto.BlogPostRequest;
import com.secogroupe.app.dto.BlogPostResponse;
import com.secogroupe.app.dto.PageResponse;
import com.secogroupe.app.entity.BlogPost;
import com.secogroupe.app.entity.BlogStatus;
import com.secogroupe.app.entity.Employee;
import com.secogroupe.app.exception.ResourceNotFoundException;
import com.secogroupe.app.repository.BlogPostRepository;
import com.secogroupe.app.repository.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogPostRepository blogPostRepository;
    private final EmployeeRepository employeeRepository;

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]+");

    // ──────────────── Management (admin) ────────────────

    public PageResponse<BlogPostResponse> getAll(int page, int size, String sortField, String sortOrder, String filter) {
        String field = (sortField != null && !sortField.isBlank()) ? sortField : "createdAt";
        Sort sort = Sort.by("desc".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
        Pageable pageable = PageRequest.of(page, size, sort);
        String f = (filter != null && !filter.isBlank()) ? filter : "";

        Page<BlogPost> result = f.isEmpty()
                ? blogPostRepository.findAll(pageable)
                : blogPostRepository.search(f, pageable);

        return toPage(result, page, size);
    }

    public BlogPostResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public BlogPostResponse create(BlogPostRequest request) {
        BlogPost post = new BlogPost();
        apply(post, request);
        post.setSlug(resolveSlug(request.getSlug(), request.getTitle(), null));
        return toResponse(blogPostRepository.save(post));
    }

    @Transactional
    public BlogPostResponse update(Long id, BlogPostRequest request) {
        BlogPost post = findOrThrow(id);
        apply(post, request);
        post.setSlug(resolveSlug(request.getSlug(), request.getTitle(), post.getId()));
        return toResponse(blogPostRepository.save(post));
    }

    @Transactional
    public void delete(Long id) {
        if (!blogPostRepository.existsById(id)) {
            throw new ResourceNotFoundException("Article introuvable");
        }
        blogPostRepository.deleteById(id);
    }

    // ──────────────── Public (published only) ────────────────

    public PageResponse<BlogPostResponse> getPublished(int page, int size, String sortField, String sortOrder, String filter) {
        String field = (sortField != null && !sortField.isBlank()) ? sortField : "publishedAt";
        Sort sort = Sort.by("asc".equalsIgnoreCase(sortOrder) ? Sort.Direction.ASC : Sort.Direction.DESC, field);
        Pageable pageable = PageRequest.of(page, size, sort);
        String f = (filter != null && !filter.isBlank()) ? filter : "";

        Page<BlogPost> result = f.isEmpty()
                ? blogPostRepository.findByStatus(BlogStatus.PUBLISHED, pageable)
                : blogPostRepository.searchByStatus(f, BlogStatus.PUBLISHED, pageable);

        return toPage(result, page, size);
    }

    public BlogPostResponse getPublishedBySlug(String slug) {
        BlogPost post = blogPostRepository.findBySlugAndStatus(slug, BlogStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Article introuvable"));
        return toResponse(post);
    }

    // ──────────────── helpers ────────────────

    private void apply(BlogPost post, BlogPostRequest request) {
        post.setTitle(request.getTitle());
        post.setExcerpt(request.getExcerpt());
        post.setContent(request.getContent());
        post.setCoverImage(request.getCoverImage());
        post.setCategory(request.getCategory());
        if (request.getTags() != null) {
            post.setTags(request.getTags());
        }

        if (request.getAuthorId() != null) {
            Employee author = employeeRepository.findById(request.getAuthorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employé (auteur) introuvable"));
            post.setAuthor(author);
        } else {
            post.setAuthor(null);
        }

        BlogStatus newStatus = request.getStatus() != null ? request.getStatus() : BlogStatus.DRAFT;
        // Renseigne publishedAt au premier passage en PUBLISHED ; le remet à null si dépublié.
        if (newStatus == BlogStatus.PUBLISHED && post.getPublishedAt() == null) {
            post.setPublishedAt(LocalDateTime.now());
        } else if (newStatus == BlogStatus.DRAFT) {
            post.setPublishedAt(null);
        }
        post.setStatus(newStatus);
    }

    private BlogPost findOrThrow(Long id) {
        return blogPostRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article introuvable"));
    }

    /** Génère un slug unique depuis le slug fourni (ou le titre), en excluant l'article {@code selfId}. */
    private String resolveSlug(String providedSlug, String title, Long selfId) {
        String base = slugify((providedSlug != null && !providedSlug.isBlank()) ? providedSlug : title);
        if (base.isEmpty()) {
            base = "article";
        }
        String candidate = base;
        int counter = 2;
        while (isSlugTaken(candidate, selfId)) {
            candidate = base + "-" + counter++;
        }
        return candidate;
    }

    private boolean isSlugTaken(String slug, Long selfId) {
        return blogPostRepository.findBySlug(slug)
                .map(existing -> !existing.getId().equals(selfId))
                .orElse(false);
    }

    private String slugify(String input) {
        String noWhitespace = WHITESPACE.matcher(input.trim()).replaceAll("-");
        String normalized = Normalizer.normalize(noWhitespace, Normalizer.Form.NFD);
        String slug = NON_LATIN.matcher(normalized).replaceAll("");
        slug = slug.replaceAll("-{2,}", "-").replaceAll("^-|-$", "");
        return slug.toLowerCase(Locale.ROOT);
    }

    private PageResponse<BlogPostResponse> toPage(Page<BlogPost> result, int page, int size) {
        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page,
                size);
    }

    private BlogPostResponse toResponse(BlogPost b) {
        BlogPostResponse r = new BlogPostResponse();
        r.setId(b.getId());
        r.setTitle(b.getTitle());
        r.setSlug(b.getSlug());
        r.setExcerpt(b.getExcerpt());
        r.setContent(b.getContent());
        r.setCoverImage(b.getCoverImage());
        r.setStatus(b.getStatus());
        r.setPublishedAt(b.getPublishedAt());
        r.setCategory(b.getCategory());
        r.setTags(b.getTags());
        r.setCreatedAt(b.getCreatedAt());
        r.setUpdatedAt(b.getUpdatedAt());

        Employee author = b.getAuthor();
        if (author != null) {
            r.setAuthorId(author.getId());
            r.setAuthorName(((author.getFirstName() != null ? author.getFirstName() : "") + " "
                    + (author.getLastName() != null ? author.getLastName() : "")).trim());
            r.setAuthorPhotoUrl(author.getPhotoUrl());
        }
        return r;
    }
}
