package com.premiernuts.ecommerce.jpa.repository;

import com.premiernuts.ecommerce.core.constants.CommonConstants;
import com.premiernuts.ecommerce.core.utils.StringHelper;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationSearchDTO;
import com.premiernuts.ecommerce.jpa.domain.EcomOrder;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public final class EcomOrderSpecification {

    private static final ZoneOffset VN_OFFSET = ZoneOffset.ofHours(CommonConstants.VN_TIMEZONE_OFFSET_HOURS);

    private EcomOrderSpecification() {
    }

    public static Specification<EcomOrder> filter(
            Long companyId,
            String channel,
            ReconciliationSearchDTO search
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (companyId != null) {
                predicates.add(cb.equal(root.get("companyId"), companyId));
            }
            if (StringHelper.isNotBlank(channel)) {
                predicates.add(cb.equal(root.get("channel"), StringHelper.toUpperCase(channel)));
            }
            if (search == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }
            if (StringHelper.isNotBlank(search.getReconcileStatus())
                    && !CommonConstants.FILTER_ALL.equalsIgnoreCase(StringHelper.trim(search.getReconcileStatus()))) {
                predicates.add(cb.equal(root.get("reconcileStatus"), StringHelper.toUpperCase(search.getReconcileStatus())));
            }
            if (Boolean.TRUE.equals(search.getOnlyDiscrepancy())) {
                predicates.add(cb.isTrue(root.get("hasDiscrepancy")));
            }
            if (search.getFromDate() != null) {
                Instant start = search.getFromDate().atStartOfDay(VN_OFFSET).toInstant();
                predicates.add(cb.or(
                        cb.greaterThanOrEqualTo(root.get("deliveredAt"), start),
                        cb.and(cb.isNull(root.get("deliveredAt")), cb.greaterThanOrEqualTo(root.get("orderCreatedAt"), start))
                ));
            }
            if (search.getToDate() != null) {
                Instant end = search.getToDate().plusDays(1).atStartOfDay(VN_OFFSET).toInstant();
                predicates.add(cb.or(
                        cb.lessThan(root.get("deliveredAt"), end),
                        cb.and(cb.isNull(root.get("deliveredAt")), cb.lessThan(root.get("orderCreatedAt"), end))
                ));
            }
            if (StringHelper.isNotBlank(search.getKeyword())) {
                String pattern = StringHelper.toLikePattern(search.getKeyword());
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("orderId")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("trackingId"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("invoiceNumber"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("buyerInvoiceName"), "")), pattern)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
