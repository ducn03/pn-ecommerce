package com.premiernuts.ecommerce.jpa.domain;

import com.premiernuts.ecommerce.core.enums.EChannel;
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

@Getter
@Setter
@Entity
@Table(name = "t_ecom_order_item")
public class EcomOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_record_id", nullable = false)
    private Long orderRecordId;

    @Column(name = "company_id", nullable = false)
    private Long companyId = 1L;

    @Column(name = "channel", nullable = false, length = 30)
    private String channel = EChannel.TIKTOK_SHOP.name();

    @Column(name = "order_id", nullable = false, length = 64)
    private String orderId;

    @Column(name = "line_no", nullable = false)
    private Integer lineNo = 1;

    @Column(name = "platform_sku_id", length = 64)
    private String platformSkuId;

    @Column(name = "seller_sku", length = 100)
    private String sellerSku;

    @Column(name = "canonical_code", length = 50)
    private String canonicalCode;

    @Column(name = "product_name", nullable = false, length = 300)
    private String productName;

    @Column(name = "variation", length = 100)
    private String variation;

    @Column(name = "unit", nullable = false, length = 30)
    private String unit = "Gói";

    @Column(name = "quantity", nullable = false)
    private Integer quantity = 1;

    @Column(name = "return_quantity", nullable = false)
    private Integer returnQuantity = 0;

    @Column(name = "unit_original_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitOriginalPrice = BigDecimal.ZERO;

    @Column(name = "subtotal_before_discount", nullable = false, precision = 18, scale = 2)
    private BigDecimal subtotalBeforeDiscount = BigDecimal.ZERO;

    @Column(name = "seller_discount", nullable = false, precision = 18, scale = 2)
    private BigDecimal sellerDiscount = BigDecimal.ZERO;

    @Column(name = "platform_discount", nullable = false, precision = 18, scale = 2)
    private BigDecimal platformDiscount = BigDecimal.ZERO;

    @Column(name = "payment_discount", nullable = false, precision = 18, scale = 2)
    private BigDecimal paymentDiscount = BigDecimal.ZERO;

    @Column(name = "subtotal_after_discount", nullable = false, precision = 18, scale = 2)
    private BigDecimal subtotalAfterDiscount = BigDecimal.ZERO;

    @Column(name = "shipping_fee_buyer", nullable = false, precision = 18, scale = 2)
    private BigDecimal shippingFeeBuyer = BigDecimal.ZERO;

    @Column(name = "item_buyer_paid", nullable = false, precision = 18, scale = 2)
    private BigDecimal itemBuyerPaid = BigDecimal.ZERO;

    @Column(name = "source_row_no")
    private Integer sourceRowNo;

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
