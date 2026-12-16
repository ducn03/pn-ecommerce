package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReconciliationResponseDTO {
    private ReconciliationSummaryDTO summary;
    private List<ReconciliationRowDTO> rows;
}
