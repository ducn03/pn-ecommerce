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
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "t_ecom_withdrawal")
public class EcomWithdrawal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId = 1L;

    @Column(name = "channel", nullable = false, length = 30)
    private String channel = EChannel.TIKTOK_SHOP.name();

    @Column(name = "tx_type", nullable = false, length = 40)
    private String txType;

    @Column(name = "reference_id", nullable = false, length = 80)
    private String referenceId;

    @Column(name = "requested_at")
    private LocalDate requestedAt;

    @Column(name = "succeeded_at")
    private LocalDate succeededAt;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "tx_status", length = 40)
    private String txStatus;

    @Column(name = "bank_account_masked", length = 80)
    private String bankAccountMasked;

    @Column(name = "import_batch_id")
    private Long importBatchId;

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
