package com.premiernuts.ecommerce.features.reconciliation.parser;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
public class ParsedIncomeRow {
    private int sourceRowNo;
    private String orderId;
    private String transactionType;
    private LocalDate orderCreatedDate;
    private LocalDate settledDate;
    private BigDecimal settlementAmount = BigDecimal.ZERO;
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private BigDecimal subtotalAfterSellerDiscount = BigDecimal.ZERO;
    private BigDecimal subtotalBeforeDiscount = BigDecimal.ZERO;
    private BigDecimal sellerDiscount = BigDecimal.ZERO;
    private BigDecimal refundAfterSellerDiscount = BigDecimal.ZERO;
    private BigDecimal totalFees = BigDecimal.ZERO;
    private BigDecimal buyerPaid = BigDecimal.ZERO;
    private BigDecimal platformDiscount = BigDecimal.ZERO;
    private Map<String, BigDecimal> feeBreakdown = new LinkedHashMap<>();
}
