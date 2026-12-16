package com.premiernuts.ecommerce.jpa.repository;

import com.premiernuts.ecommerce.jpa.domain.EcomOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EcomOrderItemRepository extends JpaRepository<EcomOrderItem, Long> {

    List<EcomOrderItem> findAllByOrderRecordIdOrderByLineNoAsc(Long orderRecordId);

    List<EcomOrderItem> findAllByOrderRecordIdInOrderByOrderRecordIdAscLineNoAsc(List<Long> orderRecordIds);

    void deleteAllByOrderRecordId(Long orderRecordId);
}
