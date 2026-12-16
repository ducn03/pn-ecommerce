package com.premiernuts.ecommerce.features.reconciliation.controller;

import com.premiernuts.ecommerce.core.aop.LogActivity;
import com.premiernuts.ecommerce.core.constants.CommonConstants;
import com.premiernuts.ecommerce.core.dto.ResponseData;
import com.premiernuts.ecommerce.core.enums.EPermission;
import com.premiernuts.ecommerce.core.security.UserContext;
import com.premiernuts.ecommerce.core.security.UserPrincipal;
import com.premiernuts.ecommerce.core.utils.ResponseUtils;
import com.premiernuts.ecommerce.features.reconciliation.constants.EcommerceEndpoints;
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
import com.premiernuts.ecommerce.features.reconciliation.service.EcommerceService;
import com.premiernuts.ecommerce.features.reconciliation.validator.EcommerceValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping(EcommerceEndpoints.BASE)
@RequiredArgsConstructor
public class EcommerceController {

    private final EcommerceService ecommerceService;
    private final EcommerceValidator ecommerceValidator;

    @PostMapping(value = EcommerceEndpoints.IMPORT_TIKTOK, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_MANAGE, EPermission.Names.FINANCE_MANAGE})
    public ResponseEntity<ResponseData<ImportResultDTO>> importTikTok(
            @RequestParam(value = "orderFile", required = false) MultipartFile orderFile,
            @RequestParam(value = "incomeFile", required = false) MultipartFile incomeFile
    ) {
        ecommerceValidator.validateImportFiles(orderFile, incomeFile);
        UserPrincipal principal = UserContext.get();
        Long companyId = resolveCompanyId(principal);
        Long userId = null;
        String username = "system";
        if (principal != null) {
            userId = principal.getUserId();
            username = principal.getUsername();
        }
        ImportResultDTO result = ecommerceService.importTikTokFiles(orderFile, incomeFile, companyId, userId, username);
        return ResponseUtils.toSuccess(result);
    }

    @GetMapping(EcommerceEndpoints.IMPORTS)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_VIEW, EPermission.Names.FINANCE_VIEW})
    public ResponseEntity<ResponseData<List<ImportBatchDTO>>> getImportBatches() {
        Long companyId = resolveCompanyId(UserContext.get());
        return ResponseUtils.toSuccess(ecommerceService.getImportBatches(companyId));
    }

    @GetMapping(EcommerceEndpoints.RECONCILIATION)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_VIEW, EPermission.Names.FINANCE_VIEW})
    public ResponseEntity<ResponseData<ReconciliationResponseDTO>> getReconciliation(
            @ModelAttribute ReconciliationSearchDTO search
    ) {
        Long companyId = resolveCompanyId(UserContext.get());
        return ResponseUtils.toSuccess(ecommerceService.getReconciliation(companyId, search));
    }

    @GetMapping(EcommerceEndpoints.INVOICES)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_VIEW, EPermission.Names.FINANCE_VIEW})
    public ResponseEntity<ResponseData<List<InvoiceRowDTO>>> getInvoices(
            @ModelAttribute ReconciliationSearchDTO search
    ) {
        Long companyId = resolveCompanyId(UserContext.get());
        return ResponseUtils.toSuccess(ecommerceService.getInvoices(companyId, search));
    }

    @PutMapping(EcommerceEndpoints.INVOICE_BY_ID)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_MANAGE, EPermission.Names.FINANCE_MANAGE})
    public ResponseEntity<ResponseData<InvoiceRowDTO>> updateInvoice(
            @PathVariable Long id,
            @RequestBody UpdateInvoiceDTO request
    ) {
        ecommerceValidator.validateUpdateInvoice(request);
        return ResponseUtils.toSuccess(ecommerceService.updateInvoice(id, request));
    }

    @PatchMapping(EcommerceEndpoints.INVOICE_BULK_TAX)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_MANAGE, EPermission.Names.FINANCE_MANAGE})
    public ResponseEntity<ResponseData<Integer>> bulkUpdateTax(@RequestBody BulkTaxUpdateDTO request) {
        ecommerceValidator.validateBulkTaxUpdate(request);
        return ResponseUtils.toSuccess(ecommerceService.bulkUpdateTax(request));
    }

    @GetMapping(EcommerceEndpoints.EXPORT_TIKTOK)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_VIEW, EPermission.Names.FINANCE_VIEW})
    public ResponseEntity<byte[]> exportTikTok(@ModelAttribute ReconciliationSearchDTO search) {
        Long companyId = resolveCompanyId(UserContext.get());
        byte[] content = ecommerceService.exportTikTokWorkbook(companyId, search);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("PremierNuts_TikTok_DoiChieu_HoaDon.xlsx", StandardCharsets.UTF_8)
                        .build()
        );
        return ResponseEntity.ok().headers(headers).body(content);
    }

    @GetMapping(EcommerceEndpoints.SKU_MAPPINGS)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_VIEW, EPermission.Names.FINANCE_VIEW})
    public ResponseEntity<ResponseData<List<SkuMappingDTO>>> getSkuMappings(
            @RequestParam(required = false) String channel
    ) {
        Long companyId = resolveCompanyId(UserContext.get());
        return ResponseUtils.toSuccess(ecommerceService.getSkuMappings(companyId, channel));
    }

    @PostMapping(EcommerceEndpoints.SKU_MAPPINGS)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_MANAGE, EPermission.Names.FINANCE_MANAGE})
    public ResponseEntity<ResponseData<SkuMappingDTO>> createSkuMapping(@RequestBody SaveSkuMappingDTO request) {
        ecommerceValidator.validateSaveSkuMapping(request);
        Long companyId = resolveCompanyId(UserContext.get());
        return ResponseUtils.toSuccess(ecommerceService.createSkuMapping(companyId, request));
    }

    @PutMapping(EcommerceEndpoints.SKU_MAPPING_BY_ID)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_MANAGE, EPermission.Names.FINANCE_MANAGE})
    public ResponseEntity<ResponseData<SkuMappingDTO>> updateSkuMapping(
            @PathVariable Long id,
            @RequestBody SaveSkuMappingDTO request
    ) {
        ecommerceValidator.validateSaveSkuMapping(request);
        return ResponseUtils.toSuccess(ecommerceService.updateSkuMapping(id, request));
    }

    @GetMapping(EcommerceEndpoints.WITHDRAWALS)
    @LogActivity(requireAuth = true, permissions = {EPermission.Names.ECOMMERCE_VIEW, EPermission.Names.FINANCE_VIEW})
    public ResponseEntity<ResponseData<List<WithdrawalDTO>>> getWithdrawals(
            @RequestParam(required = false) String channel
    ) {
        Long companyId = resolveCompanyId(UserContext.get());
        return ResponseUtils.toSuccess(ecommerceService.getWithdrawals(companyId, channel));
    }

    private Long resolveCompanyId(UserPrincipal principal) {
        if (principal != null && principal.getCompanyId() != null) {
            return principal.getCompanyId();
        }
        return CommonConstants.DEFAULT_COMPANY_ID;
    }
}
