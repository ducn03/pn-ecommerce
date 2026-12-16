package com.premiernuts.ecommerce.jpa.repository;

import com.premiernuts.ecommerce.jpa.domain.EcomImportBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EcomImportBatchRepository extends JpaRepository<EcomImportBatch, Long> {

    List<EcomImportBatch> findTop50ByCompanyIdOrderByCreatedAtDesc(Long companyId);
}
