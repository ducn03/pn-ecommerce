package com.premiernuts.ecommerce.jpa.repository;

import com.premiernuts.ecommerce.jpa.domain.EcomSkuMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EcomSkuMappingRepository extends JpaRepository<EcomSkuMapping, Long> {

    List<EcomSkuMapping> findAllByCompanyIdAndChannelOrderByCanonicalCodeAscSellerSkuAsc(Long companyId, String channel);

    Optional<EcomSkuMapping> findByCompanyIdAndChannelAndSellerSku(Long companyId, String channel, String sellerSku);
}
