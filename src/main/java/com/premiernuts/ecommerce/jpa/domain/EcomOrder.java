package com.premiernuts.ecommerce.jpa.domain;

import com.premiernuts.ecommerce.core.enums.EChannel;
import com.premiernuts.ecommerce.core.enums.EReconcileStatus;
import com.premiernuts.ecommerce.core.enums.EStatus;
import com.premiernuts.ecommerce.core.utils.DateTimeHelper;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "t_ecom_order")
public class EcomOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId = 1L;

    @Column(name = "channel", nullable = false, length = 30)
    private String channel = EChannel.TIKTOK_SHOP.name();

    @Column(name = "order_id", nullable = false, length = 64)
    private String orderId;

    @Column(name = "order_status", length = 60)
    private String orderStatus;

    @Column(name = "order_substatus", length = 60)
    private String orderSubstatus;

    @Column(name = "cancel_return_type", length = 60)
    private String cancelReturnType;

    @Column(name = "cancel_reason", length = 255)
    private String cancelReason;

    @Column(name = "order_created_at")
    private Instant orderCreatedAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "shipping_provider", length = 100)
    private String shippingProvider;

    @Column(name = "tracking_id", length = 100)
    private String trackingId;

    @Column(name = "payment_method", length = 100)
    private String paymentMethod;

    @Column(name = "order_channel", length = 80)
    private String orderChannel;

    @Column(name = "creator_handle", length = 120)
    private String creatorHandle;

    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity = 0;

    @Column(name = "original_price_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal originalPriceTotal = BigDecimal.ZERO;

    @Column(name = "seller_discount_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal sellerDiscountTotal = BigDecimal.ZERO;

    @Column(name = "platform_voucher_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal platformVoucherTotal = BigDecimal.ZERO;

    @Column(name = "payment_discount_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal paymentDiscountTotal = BigDecimal.ZERO;

    @Column(name = "after_discount_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal afterDiscountTotal = BigDecimal.ZERO;

    @Column(name = "shipping_fee_buyer", nullable = false, precision = 18, scale = 2)
    private BigDecimal shippingFeeBuyer = BigDecimal.ZERO;

    @Column(name = "buyer_paid_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal buyerPaidTotal = BigDecimal.ZERO;

    @Column(name = "order_refund_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal orderRefundAmount = BigDecimal.ZERO;

    @Column(name = "order_source_rows", length = 120)
    private String orderSourceRows;

    @Column(name = "order_batch_id")
    private Long orderBatchId;

    @Column(name = "has_income", nullable = false)
    private Boolean hasIncome = Boolean.FALSE;

    @Column(name = "settled_at")
    private LocalDate settledAt;

    @Column(name = "income_total_revenue", nullable = false, precision = 18, scale = 2)
    private BigDecimal incomeTotalRevenue = BigDecimal.ZERO;

    @Column(name = "income_refund_after_discount", nullable = false, precision = 18, scale = 2)
    private BigDecimal incomeRefundAfterDiscount = BigDecimal.ZERO;

    @Column(name = "net_platform_fee", precision = 18, scale = 2)
    private BigDecimal netPlatformFee;

    @Column(name = "settlement_amount", precision = 18, scale = 2)
    private BigDecimal settlementAmount;

    @Column(name = "fees_detail_json", columnDefinition = "TEXT")
    private String feesDetailJson;

    @Column(name = "income_source_row")
    private Integer incomeSourceRow;

    @Column(name = "income_batch_id")
    private Long incomeBatchId;

    @Column(name = "reconcile_status", nullable = false, length = 40)
    private String reconcileStatus = EReconcileStatus.DELIVERED_NO_INCOME.name();

    @Column(name = "price_diff", nullable = false, precision = 18, scale = 2)
    private BigDecimal priceDiff = BigDecimal.ZERO;

    @Column(name = "settlement_diff", precision = 18, scale = 2)
    private BigDecimal settlementDiff;

    @Column(name = "has_discrepancy", nullable = false)
    private Boolean hasDiscrepancy = Boolean.FALSE;

    // Kế toán lập hóa đơn (BẢO TOÀN 100% KHI RE-IMPORT)
    @Column(name = "buyer_invoice_name", length = 200)
    private String buyerInvoiceName;

    @Column(name = "buyer_invoice_address", length = 350)
    private String buyerInvoiceAddress;

    @Column(name = "buyer_tax_code", length = 50)
    private String buyerTaxCode;

    @Column(name = "buyer_verified", nullable = false)
    private Boolean buyerVerified = Boolean.FALSE;

    @Column(name = "tax_basis", length = 30)
    private String taxBasis;

    @Column(name = "vat_rate", precision = 5, scale = 4)
    private BigDecimal vatRate;

    @Column(name = "amount_before_vat", precision = 18, scale = 2)
    private BigDecimal amountBeforeVat;

    @Column(name = "vat_amount", precision = 18, scale = 2)
    private BigDecimal vatAmount;

    @Column(name = "invoice_total_amount", precision = 18, scale = 2)
    private BigDecimal invoiceTotalAmount;

    @Column(name = "invoice_date")
    private LocalDate invoiceDate;

    @Column(name = "invoice_number", length = 60)
    private String invoiceNumber;

    @Column(name = "invoice_note", length = 300)
    private String invoiceNote;

    @Column(name = "status", nullable = false, length = 20)
    private String status = EStatus.ACTIVE.name();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = DateTimeHelper.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = DateTimeHelper.now();
    }
}
