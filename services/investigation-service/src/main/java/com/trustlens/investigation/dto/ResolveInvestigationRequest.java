package com.trustlens.investigation.dto;

import com.trustlens.investigation.entity.InvestigationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResolveInvestigationRequest(

    @NotNull
    InvestigationStatus decision,

    @NotBlank
    @Size(max = 5000)
    String reason
) {
}
