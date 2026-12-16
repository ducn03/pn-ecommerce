package com.premiernuts.ecommerce.jpa.repository;

import com.premiernuts.ecommerce.jpa.domain.EcomOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EcomOrderRepository extends JpaRepository<EcomOrder, Long>, JpaSpecificationExecutor<EcomOrder> {

    Optional<EcomOrder> findByCompanyIdAndChannelAndOrderId(Long companyId, String channel, String orderId);

    List<EcomOrder> findAllByIdIn(List<Long> ids);
}
