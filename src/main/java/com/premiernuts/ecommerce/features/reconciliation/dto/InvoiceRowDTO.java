package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class InvoiceRowDTO {
    private int rowNo;
    private Long orderRecordId;
    private String orderId;
    private LocalDate deliveredDate;
    private String buyerInvoiceName;
    private String buyerInvoiceAddress;
    private String buyerTaxCode;
    private Boolean buyerVerified;
    private String productName;
    private String canonicalCode;
    private String unit;
    private Integer quantity;
    private BigDecimal referencePriceAfterSellerDiscount;
    private BigDecimal buyerPaid;
    private BigDecimal platformVoucher;
    private String taxBasis;
    private BigDecimal vatRate;
    private BigDecimal unitPriceBeforeVat;
    private BigDecimal amountBeforeVat;
    private BigDecimal vatAmount;
    private BigDecimal invoiceTotalAmount;
    private LocalDate invoiceDate;
    private String invoiceNumber;
    private String invoiceNote;
    private String pendingAction;
    private String reconcileStatus;
}
