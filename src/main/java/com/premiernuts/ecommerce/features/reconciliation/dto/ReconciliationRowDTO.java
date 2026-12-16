package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class ReconciliationRowDTO {
    private int rowNo;
    private Long orderRecordId;
    private Long itemId;
    private String orderId;
    private boolean firstLineOfOrder;
    private int orderItemCount;
    private LocalDate deliveredDate;
    private String productName;
    private String sellerSku;
    private String canonicalCode;
    private Integer quantity;
    private String unit;
    private BigDecimal originalPrice;
    private BigDecimal sellerDiscount;
    private BigDecimal platformVoucher;
    private BigDecimal paymentDiscount;
    private BigDecimal afterDiscountPrice;
    private BigDecimal buyerPaid;
    private BigDecimal shippingFeeBuyer;
    private BigDecimal netPlatformFee;
    private BigDecimal settlementAmount;
    private BigDecimal priceDiff;
    private BigDecimal settlementDiff;
    private boolean hasDiscrepancy;
    private String reconcileStatus;
    private String sourceStatusLabel;
    private String sourceTraceLabel;
}
