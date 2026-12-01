package com.secogroupe.app.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.secogroupe.app.dto.PageResponse;
import com.secogroupe.app.dto.PreferredVendorRequestDto;
import com.secogroupe.app.dto.PreferredVendorResponse;
import com.secogroupe.app.dto.PreferredVendorUpdateRequest;
import com.secogroupe.app.service.PreferredVendorService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PreferredVendorController {

    private final PreferredVendorService preferredVendorService;

    // ──────────────── Public submission ────────────────

    @PostMapping("/public/v1/preferred-vendors")
    public ResponseEntity<Map<String, String>> submit(@Valid @RequestBody PreferredVendorRequestDto dto) {
        preferredVendorService.submit(dto);
        return ResponseEntity.ok(Map.of(
                "message", "Thank you! Your vendor application has been received. Our team will review it and get back to you shortly."));
    }

    // ──────────────── Management (admin) ────────────────

    @PreAuthorize("hasAuthority('READ_VENDOR')")
    @GetMapping("/api/v1/preferred-vendors")
    public ResponseEntity<PageResponse<PreferredVendorResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String sortField,
            @RequestParam(defaultValue = "desc") String sortOrder,
            @RequestParam(defaultValue = "") String globalFilter) {
        return ResponseEntity.ok(preferredVendorService.getAll(page, size, sortField, sortOrder, globalFilter));
    }

    @PreAuthorize("hasAuthority('READ_VENDOR')")
    @GetMapping("/api/v1/preferred-vendors/{id}")
    public ResponseEntity<PreferredVendorResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(preferredVendorService.getById(id));
    }

    @PreAuthorize("hasAuthority('UPDATE_VENDOR')")
    @PutMapping("/api/v1/preferred-vendors/{id}")
    public ResponseEntity<PreferredVendorResponse> update(@PathVariable Long id,
                                                          @Valid @RequestBody PreferredVendorUpdateRequest request) {
        return ResponseEntity.ok(preferredVendorService.update(id, request));
    }

    @PreAuthorize("hasAuthority('DELETE_VENDOR')")
    @DeleteMapping("/api/v1/preferred-vendors/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        preferredVendorService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // ──────────────── Export ────────────────

    @PreAuthorize("hasAuthority('READ_VENDOR')")
    @GetMapping("/api/v1/preferred-vendors/export/csv")
    public ResponseEntity<byte[]> exportCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"preferred-vendors.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(preferredVendorService.exportCsv());
    }

    @PreAuthorize("hasAuthority('READ_VENDOR')")
    @GetMapping("/api/v1/preferred-vendors/export/json")
    public ResponseEntity<byte[]> exportJson() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"preferred-vendors.json\"")
                .contentType(MediaType.APPLICATION_JSON)
                .body(preferredVendorService.exportJson());
    }
}
