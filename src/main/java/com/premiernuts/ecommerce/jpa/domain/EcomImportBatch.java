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

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "t_ecom_import_batch")
public class EcomImportBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false)
    private Long companyId = 1L;

    @Column(name = "channel", nullable = false, length = 30)
    private String channel = EChannel.TIKTOK_SHOP.name();

    @Column(name = "file_type", nullable = false, length = 30)
    private String fileType;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "period_from")
    private LocalDate periodFrom;

    @Column(name = "period_to")
    private LocalDate periodTo;

    @Column(name = "total_rows", nullable = false)
    private Integer totalRows = 0;

    @Column(name = "inserted_count", nullable = false)
    private Integer insertedCount = 0;

    @Column(name = "updated_count", nullable = false)
    private Integer updatedCount = 0;

    @Column(name = "discrepancy_count", nullable = false)
    private Integer discrepancyCount = 0;

    @Column(name = "summary_note", columnDefinition = "TEXT")
    private String summaryNote;

    @Column(name = "uploaded_by")
    private Long uploadedBy;

    @Column(name = "uploaded_by_name", length = 120)
    private String uploadedByName;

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
