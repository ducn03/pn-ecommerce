package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class UpdateInvoiceDTO {
    private String buyerInvoiceName;
    private String buyerInvoiceAddress;
    private String buyerTaxCode;
    private Boolean buyerVerified;
    private String taxBasis;
    private BigDecimal vatRate;
    private LocalDate invoiceDate;
    private String invoiceNumber;
    private String invoiceNote;
}
