package com.premiernuts.ecommerce.jpa.repository;

import com.premiernuts.ecommerce.core.utils.StringHelper;
import com.premiernuts.ecommerce.jpa.domain.EcomOrder;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public final class EcomOrderSpecification {

    private EcomOrderSpecification() {
    }

    public static Specification<EcomOrder> buildSearchSpec(
            Long companyId,
            String channel,
            String reconcileStatus,
            Boolean onlyDiscrepancy,
            LocalDate fromDate,
            LocalDate toDate,
            String keyword
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (companyId != null) {
                predicates.add(cb.equal(root.get("companyId"), companyId));
            }
            if (StringHelper.isNotBlank(channel)) {
                predicates.add(cb.equal(root.get("channel"), StringHelper.toUpperCase(channel)));
            }
            if (StringHelper.isNotBlank(reconcileStatus) && !"ALL".equalsIgnoreCase(StringHelper.trim(reconcileStatus))) {
                predicates.add(cb.equal(root.get("reconcileStatus"), StringHelper.toUpperCase(reconcileStatus)));
            }
            if (Boolean.TRUE.equals(onlyDiscrepancy)) {
                predicates.add(cb.isTrue(root.get("hasDiscrepancy")));
            }
            if (fromDate != null) {
                Instant start = fromDate.atStartOfDay(ZoneOffset.ofHours(7)).toInstant();
                predicates.add(cb.or(
                        cb.greaterThanOrEqualTo(root.get("deliveredAt"), start),
                        cb.and(cb.isNull(root.get("deliveredAt")), cb.greaterThanOrEqualTo(root.get("orderCreatedAt"), start))
                ));
            }
            if (toDate != null) {
                Instant end = toDate.plusDays(1).atStartOfDay(ZoneOffset.ofHours(7)).toInstant();
                predicates.add(cb.or(
                        cb.lessThan(root.get("deliveredAt"), end),
                        cb.and(cb.isNull(root.get("deliveredAt")), cb.lessThan(root.get("orderCreatedAt"), end))
                ));
            }
            if (StringHelper.isNotBlank(keyword)) {
                String pattern = "%" + StringHelper.toLowerCase(keyword) + "%";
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
