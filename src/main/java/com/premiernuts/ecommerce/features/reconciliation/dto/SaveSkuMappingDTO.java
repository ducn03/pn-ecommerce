package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SaveSkuMappingDTO {
    private String channel;
    private String sellerSku;
    private String canonicalCode;
    private String canonicalName;
    private String unit;
    private BigDecimal defaultVatRate;
    private String note;
}
