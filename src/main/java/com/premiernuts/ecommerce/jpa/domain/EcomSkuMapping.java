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
@Table(name = "m_ecom_sku_mapping")
public class EcomSkuMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId = 1L;

    @Column(name = "channel", nullable = false, length = 30)
    private String channel = EChannel.TIKTOK_SHOP.name();

    @Column(name = "seller_sku", nullable = false, length = 100)
    private String sellerSku;

    @Column(name = "canonical_code", nullable = false, length = 50)
    private String canonicalCode;

    @Column(name = "canonical_name", nullable = false, length = 255)
    private String canonicalName;

    @Column(name = "unit", nullable = false, length = 30)
    private String unit = "Gói";

    @Column(name = "default_vat_rate", precision = 5, scale = 4)
    private BigDecimal defaultVatRate;

    @Column(name = "note", length = 255)
    private String note;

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
