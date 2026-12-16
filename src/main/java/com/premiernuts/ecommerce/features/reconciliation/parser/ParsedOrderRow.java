package com.premiernuts.ecommerce.features.reconciliation.parser;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
public class ParsedOrderRow {
    private int sourceRowNo;
    private String orderId;
    private String orderStatus;
    private String orderSubstatus;
    private String cancelReturnType;
    private String cancelReason;
    private String platformSkuId;
    private String sellerSku;
    private String productName;
    private String variation;
    private int quantity;
    private int returnQuantity;
    private BigDecimal unitOriginalPrice = BigDecimal.ZERO;
    private BigDecimal subtotalBeforeDiscount = BigDecimal.ZERO;
    private BigDecimal platformDiscount = BigDecimal.ZERO;
    private BigDecimal sellerDiscount = BigDecimal.ZERO;
    private BigDecimal subtotalAfterDiscount = BigDecimal.ZERO;
    private BigDecimal shippingFeeAfterDiscount = BigDecimal.ZERO;
    private BigDecimal paymentPlatformDiscount = BigDecimal.ZERO;
    private BigDecimal orderAmount = BigDecimal.ZERO;
    private BigDecimal orderRefundAmount = BigDecimal.ZERO;
    private Instant createdAt;
    private Instant deliveredAt;
    private Instant cancelledAt;
    private String shippingProvider;
    private String trackingId;
    private String paymentMethod;
    private String orderChannel;
    private String creatorHandle;
}
