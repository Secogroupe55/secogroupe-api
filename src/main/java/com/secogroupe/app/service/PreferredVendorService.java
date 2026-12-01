package com.secogroupe.app.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.secogroupe.app.dto.PageResponse;
import com.secogroupe.app.dto.PreferredVendorRequestDto;
import com.secogroupe.app.dto.PreferredVendorResponse;
import com.secogroupe.app.dto.PreferredVendorUpdateRequest;
import com.secogroupe.app.dto.SseEvent;
import com.secogroupe.app.entity.PreferredVendor;
import com.secogroupe.app.exception.ResourceNotFoundException;
import com.secogroupe.app.repository.PreferredVendorRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PreferredVendorService {

    private final PreferredVendorRepository preferredVendorRepository;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    // ──────────────── Public submission ────────────────

    @Transactional
    public void submit(PreferredVendorRequestDto dto) {
        PreferredVendor entity = new PreferredVendor();
        entity.setBusinessName(dto.getBusinessName());
        entity.setServiceTypes(new ArrayList<>(dto.getServiceTypes()));
        entity.setStates(new ArrayList<>(dto.getStates()));
        entity.setCities(dto.getCities());
        entity.setContactName(dto.getContactName());
        entity.setContactEmail(dto.getContactEmail());
        entity.setContactPhone(dto.getContactPhone());
        entity.setWebsite(dto.getWebsite());
        entity.setAdditionalNotes(dto.getAdditionalNotes());
        PreferredVendor saved = preferredVendorRepository.save(entity);

        notificationService.dispatch(new SseEvent(
                "NEW_VENDOR",
                "Nouvelle candidature fournisseur",
                dto.getBusinessName() + " — " + String.join(", ", dto.getServiceTypes()),
                saved.getId()
        ));

        try {
            emailService.sendVendorNotification(dto);
        } catch (Exception e) {
            log.error("Échec notification interne pour candidature fournisseur de {}: {}",
                    dto.getContactEmail(), e.getMessage());
        }

        try {
            emailService.sendVendorConfirmation(dto);
        } catch (Exception e) {
            log.error("Échec accusé de réception pour {}: {}", dto.getContactEmail(), e.getMessage());
        }
    }

    // ──────────────── Management (admin) ────────────────

    public PageResponse<PreferredVendorResponse> getAll(int page, int size, String sortField, String sortOrder, String filter) {
        String field = (sortField != null && !sortField.isBlank()) ? sortField : "submittedAt";
        Sort sort = Sort.by("desc".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
        Pageable pageable = PageRequest.of(page, size, sort);
        String f = (filter != null && !filter.isBlank()) ? filter : "";

        Page<PreferredVendor> result = f.isEmpty()
                ? preferredVendorRepository.findAll(pageable)
                : preferredVendorRepository.search(f, pageable);

        return new PageResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page,
                size);
    }

    public PreferredVendorResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public PreferredVendorResponse update(Long id, PreferredVendorUpdateRequest request) {
        PreferredVendor vendor = findOrThrow(id);
        vendor.setStatus(request.getStatus());
        vendor.setAdminNotes(request.getAdminNotes());
        return toResponse(preferredVendorRepository.save(vendor));
    }

    @Transactional
    public void delete(Long id) {
        if (!preferredVendorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Candidature fournisseur introuvable");
        }
        preferredVendorRepository.deleteById(id);
    }

    // ──────────────── Export ────────────────

    public byte[] exportCsv() {
        List<PreferredVendor> all = preferredVendorRepository.findAll(Sort.by(Sort.Direction.DESC, "submittedAt"));
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (CSVPrinter printer = new CSVPrinter(
                new OutputStreamWriter(baos, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.builder()
                        .setHeader("id", "businessName", "serviceTypes", "states", "cities",
                                "contactName", "contactEmail", "contactPhone", "website",
                                "additionalNotes", "status", "adminNotes", "submittedAt")
                        .build())) {
            for (PreferredVendor v : all) {
                printer.printRecord(
                        v.getId(), v.getBusinessName(),
                        String.join(" | ", v.getServiceTypes()),
                        String.join(" | ", v.getStates()),
                        v.getCities(), v.getContactName(), v.getContactEmail(),
                        v.getContactPhone(), v.getWebsite(), v.getAdditionalNotes(),
                        v.getStatus(), v.getAdminNotes(),
                        v.getSubmittedAt() != null ? v.getSubmittedAt().toString() : "");
            }
        } catch (IOException ex) {
            throw new RuntimeException("Erreur export CSV", ex);
        }
        return baos.toByteArray();
    }

    public byte[] exportJson() {
        List<PreferredVendorResponse> all = preferredVendorRepository.findAll(Sort.by(Sort.Direction.DESC, "submittedAt"))
                .stream().map(this::toResponse).toList();
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(all);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException("Erreur export JSON", ex);
        }
    }

    // ──────────────── helpers ────────────────

    private PreferredVendor findOrThrow(Long id) {
        return preferredVendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature fournisseur introuvable"));
    }

    private PreferredVendorResponse toResponse(PreferredVendor v) {
        PreferredVendorResponse r = new PreferredVendorResponse();
        r.setId(v.getId());
        r.setBusinessName(v.getBusinessName());
        r.setServiceTypes(v.getServiceTypes());
        r.setStates(v.getStates());
        r.setCities(v.getCities());
        r.setContactName(v.getContactName());
        r.setContactEmail(v.getContactEmail());
        r.setContactPhone(v.getContactPhone());
        r.setWebsite(v.getWebsite());
        r.setAdditionalNotes(v.getAdditionalNotes());
        r.setStatus(v.getStatus());
        r.setAdminNotes(v.getAdminNotes());
        r.setSubmittedAt(v.getSubmittedAt());
        return r;
    }
}
