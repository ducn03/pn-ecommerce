package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class BulkTaxUpdateDTO {
    private List<Long> orderRecordIds;
    private String taxBasis;
    private BigDecimal vatRate;
}
