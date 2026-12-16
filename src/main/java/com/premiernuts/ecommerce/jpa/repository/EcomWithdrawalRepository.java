package com.premiernuts.ecommerce.jpa.repository;

import com.premiernuts.ecommerce.jpa.domain.EcomWithdrawal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EcomWithdrawalRepository extends JpaRepository<EcomWithdrawal, Long> {

    Optional<EcomWithdrawal> findByCompanyIdAndChannelAndReferenceId(Long companyId, String channel, String referenceId);

    List<EcomWithdrawal> findAllByCompanyIdAndChannelOrderByRequestedAtDescIdDesc(Long companyId, String channel);
}
