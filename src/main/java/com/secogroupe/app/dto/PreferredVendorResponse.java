package com.secogroupe.app.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.secogroupe.app.entity.VendorStatus;

import lombok.Data;

@Data
public class PreferredVendorResponse {
    private Long id;
    private String businessName;
    private List<String> serviceTypes;
    private List<String> states;
    private String cities;
    private String contactName;
    private String contactEmail;
    private String contactPhone;
    private String website;
    private String additionalNotes;
    private VendorStatus status;
    private String adminNotes;
    private LocalDateTime submittedAt;
}
