package com.secogroupe.app.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import lombok.Data;

@Entity
@Data
public class PreferredVendor {

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String businessName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "preferred_vendor_service_types", joinColumns = @JoinColumn(name = "preferred_vendor_id"))
    @OrderColumn(name = "position")
    @Column(name = "service_type")
    private List<String> serviceTypes = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "preferred_vendor_states", joinColumns = @JoinColumn(name = "preferred_vendor_id"))
    @OrderColumn(name = "position")
    @Column(name = "state")
    private List<String> states = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String cities;

    @Column(nullable = false)
    private String contactName;

    @Column(nullable = false)
    private String contactEmail;

    private String contactPhone;

    private String website;

    @Column(columnDefinition = "TEXT")
    private String additionalNotes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VendorStatus status = VendorStatus.NEW;

    @Column(columnDefinition = "TEXT")
    private String adminNotes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();
}
