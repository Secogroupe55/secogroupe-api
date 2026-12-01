package com.secogroupe.app.dto;

import com.secogroupe.app.entity.VendorStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PreferredVendorUpdateRequest {

    @NotNull(message = "Le statut est obligatoire")
    private VendorStatus status;

    private String adminNotes;
}
