package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
public class ImportBatchDTO {
    private Long id;
    private String channel;
    private String fileType;
    private String fileName;
    private LocalDate periodFrom;
    private LocalDate periodTo;
    private Integer totalRows;
    private Integer insertedCount;
    private Integer updatedCount;
    private Integer discrepancyCount;
    private String summaryNote;
    private String uploadedByName;
    private Instant createdAt;
}
