package com.premiernuts.ecommerce.features.reconciliation.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ReconciliationSummaryDTO {
    private int totalOrders;
    private int deliveredOrders;
    private int settledOrders;
    private int pendingIncomeOrders;
    private int cancelledOrders;
    private int discrepancyOrders;
    private int deliveredQuantity;
    private BigDecimal originalPriceTotal = BigDecimal.ZERO;
    private BigDecimal sellerDiscountTotal = BigDecimal.ZERO;
    private BigDecimal platformVoucherTotal = BigDecimal.ZERO;
    private BigDecimal paymentDiscountTotal = BigDecimal.ZERO;
    private BigDecimal afterDiscountTotal = BigDecimal.ZERO;
    private BigDecimal buyerPaidTotal = BigDecimal.ZERO;
    private BigDecimal netPlatformFeeTotal = BigDecimal.ZERO;
    private BigDecimal settlementAmountTotal = BigDecimal.ZERO;
}
