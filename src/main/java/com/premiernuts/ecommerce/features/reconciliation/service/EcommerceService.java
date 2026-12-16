package com.premiernuts.ecommerce.features.reconciliation.service;

import com.premiernuts.ecommerce.features.reconciliation.dto.BulkTaxUpdateDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ImportBatchDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ImportResultDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.InvoiceRowDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationResponseDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationSearchDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.SaveSkuMappingDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.SkuMappingDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.UpdateInvoiceDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.WithdrawalDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface EcommerceService {

    ImportResultDTO importTikTokFiles(MultipartFile orderFile, MultipartFile incomeFile, Long companyId, Long userId, String username);

    List<ImportBatchDTO> getImportBatches(Long companyId);

    ReconciliationResponseDTO getReconciliation(Long companyId, ReconciliationSearchDTO search);

    List<InvoiceRowDTO> getInvoices(Long companyId, ReconciliationSearchDTO search);

    InvoiceRowDTO updateInvoice(Long orderRecordId, UpdateInvoiceDTO request);

    int bulkUpdateTax(BulkTaxUpdateDTO request);

    byte[] exportTikTokWorkbook(Long companyId, ReconciliationSearchDTO search);

    List<SkuMappingDTO> getSkuMappings(Long companyId, String channel);

    SkuMappingDTO createSkuMapping(Long companyId, SaveSkuMappingDTO request);

    SkuMappingDTO updateSkuMapping(Long id, SaveSkuMappingDTO request);

    List<WithdrawalDTO> getWithdrawals(Long companyId, String channel);
}
