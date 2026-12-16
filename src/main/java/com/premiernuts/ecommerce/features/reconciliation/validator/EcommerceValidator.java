package com.premiernuts.ecommerce.features.reconciliation.validator;

import com.premiernuts.ecommerce.core.enums.ETaxBasis;
import com.premiernuts.ecommerce.core.exception.ErrorCodes;
import com.premiernuts.ecommerce.core.exception.PnException;
import com.premiernuts.ecommerce.core.utils.StringHelper;
import com.premiernuts.ecommerce.features.reconciliation.dto.BulkTaxUpdateDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.SaveSkuMappingDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.UpdateInvoiceDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Component
public class EcommerceValidator {

    public void validateImportFiles(MultipartFile orderFile, MultipartFile incomeFile) {
        boolean hasOrder = orderFile != null && !orderFile.isEmpty();
        boolean hasIncome = incomeFile != null && !incomeFile.isEmpty();
        if (!hasOrder && !hasIncome) {
            throw new PnException(ErrorCodes.VALIDATION.MISSING_EXCEL_FILE);
        }
        if (hasOrder) {
            validateXlsxExtension(orderFile.getOriginalFilename());
        }
        if (hasIncome) {
            validateXlsxExtension(incomeFile.getOriginalFilename());
        }
    }

    public void validateUpdateInvoice(UpdateInvoiceDTO request) {
        if (request == null) {
            throw new PnException(ErrorCodes.VALIDATION.INVALID_INPUT);
        }
        if (StringHelper.isNotBlank(request.getTaxBasis())) {
            validateTaxBasisAndRate(request.getTaxBasis(), request.getVatRate());
        }
    }

    public void validateBulkTaxUpdate(BulkTaxUpdateDTO request) {
        if (request == null || request.getOrderRecordIds() == null || request.getOrderRecordIds().isEmpty()) {
            throw new PnException(ErrorCodes.VALIDATION.EMPTY_ORDER_LIST);
        }
        validateTaxBasisAndRate(request.getTaxBasis(), request.getVatRate());
    }

    public void validateSaveSkuMapping(SaveSkuMappingDTO request) {
        if (request == null
                || StringHelper.isBlank(request.getSellerSku())
                || StringHelper.isBlank(request.getCanonicalName())) {
            throw new PnException(ErrorCodes.VALIDATION.INVALID_SKU_MAPPING);
        }
    }

    private void validateXlsxExtension(String filename) {
        String lower = StringHelper.toLowerCase(filename);
        if (!lower.endsWith(".xlsx")) {
            throw new PnException(ErrorCodes.VALIDATION.INVALID_FILE_FORMAT);
        }
    }

    private void validateTaxBasisAndRate(String taxBasis, BigDecimal vatRate) {
        if (StringHelper.isBlank(taxBasis)) {
            throw new PnException(ErrorCodes.VALIDATION.INVALID_TAX_CONFIG);
        }
        String normalized = StringHelper.toUpperCase(taxBasis);
        boolean validBasis = ETaxBasis.VAT_INCLUDED.name().equals(normalized)
                || ETaxBasis.VAT_EXCLUDED.name().equals(normalized)
                || ETaxBasis.NO_VAT.name().equals(normalized);
        if (!validBasis) {
            throw new PnException(ErrorCodes.VALIDATION.INVALID_TAX_CONFIG);
        }
        if (!ETaxBasis.NO_VAT.name().equals(normalized)) {
            if (vatRate == null || vatRate.compareTo(BigDecimal.ZERO) < 0 || vatRate.compareTo(BigDecimal.ONE) > 0) {
                throw new PnException(ErrorCodes.VALIDATION.INVALID_TAX_CONFIG);
            }
        }
    }
}
