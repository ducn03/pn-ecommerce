package com.premiernuts.ecommerce.features.reconciliation.mapper;

import com.premiernuts.ecommerce.core.constants.CommonConstants;
import com.premiernuts.ecommerce.core.enums.EReconcileStatus;
import com.premiernuts.ecommerce.core.enums.ETaxBasis;
import com.premiernuts.ecommerce.core.utils.MessageHelper;
import com.premiernuts.ecommerce.core.utils.StringHelper;
import com.premiernuts.ecommerce.features.reconciliation.constants.EcommerceConstants;
import com.premiernuts.ecommerce.features.reconciliation.dto.ImportBatchDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.InvoiceRowDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationRowDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.SkuMappingDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.WithdrawalDTO;
import com.premiernuts.ecommerce.jpa.domain.EcomImportBatch;
import com.premiernuts.ecommerce.jpa.domain.EcomOrder;
import com.premiernuts.ecommerce.jpa.domain.EcomOrderItem;
import com.premiernuts.ecommerce.jpa.domain.EcomSkuMapping;
import com.premiernuts.ecommerce.jpa.domain.EcomWithdrawal;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

@Component
public class EcommerceMapper {

    private static final ZoneOffset VN_OFFSET = ZoneOffset.ofHours(CommonConstants.VN_TIMEZONE_OFFSET_HOURS);
    private static final DateTimeFormatter DATE_VN = DateTimeFormatter.ofPattern(EcommerceConstants.DATE_PATTERN_VN);

    public ImportBatchDTO toBatchDTO(EcomImportBatch entity) {
        ImportBatchDTO dto = new ImportBatchDTO();
        dto.setId(entity.getId());
        dto.setChannel(entity.getChannel());
        dto.setFileType(entity.getFileType());
        dto.setFileName(entity.getFileName());
        dto.setPeriodFrom(entity.getPeriodFrom());
        dto.setPeriodTo(entity.getPeriodTo());
        dto.setTotalRows(entity.getTotalRows());
        dto.setInsertedCount(entity.getInsertedCount());
        dto.setUpdatedCount(entity.getUpdatedCount());
        dto.setDiscrepancyCount(entity.getDiscrepancyCount());
        dto.setSummaryNote(entity.getSummaryNote());
        dto.setUploadedByName(entity.getUploadedByName());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }

    public SkuMappingDTO toSkuMappingDTO(EcomSkuMapping entity) {
        SkuMappingDTO dto = new SkuMappingDTO();
        dto.setId(entity.getId());
        dto.setChannel(entity.getChannel());
        dto.setSellerSku(entity.getSellerSku());
        dto.setCanonicalCode(entity.getCanonicalCode());
        dto.setCanonicalName(entity.getCanonicalName());
        dto.setUnit(entity.getUnit());
        dto.setDefaultVatRate(entity.getDefaultVatRate());
        dto.setNote(entity.getNote());
        dto.setStatus(entity.getStatus());
        return dto;
    }

    public WithdrawalDTO toWithdrawalDTO(EcomWithdrawal entity) {
        WithdrawalDTO dto = new WithdrawalDTO();
        dto.setId(entity.getId());
        dto.setChannel(entity.getChannel());
        dto.setTxType(entity.getTxType());
        dto.setReferenceId(entity.getReferenceId());
        dto.setRequestedAt(entity.getRequestedAt());
        dto.setSucceededAt(entity.getSucceededAt());
        dto.setAmount(entity.getAmount());
        dto.setTxStatus(entity.getTxStatus());
        dto.setBankAccountMasked(entity.getBankAccountMasked());
        return dto;
    }

    public List<ReconciliationRowDTO> toReconciliationRows(EcomOrder order, List<EcomOrderItem> items, int startRowNo) {
        List<ReconciliationRowDTO> rows = new ArrayList<>();
        LocalDate deliveredDate = toVnDate(order.getDeliveredAt());

        if (items == null || items.isEmpty()) {
            ReconciliationRowDTO row = new ReconciliationRowDTO();
            row.setRowNo(startRowNo);
            row.setOrderRecordId(order.getId());
            row.setOrderId(order.getOrderId());
            row.setFirstLineOfOrder(true);
            row.setOrderItemCount(1);
            row.setDeliveredDate(deliveredDate);
            row.setProductName(MessageHelper.getMessage(EcommerceConstants.MSG_MISSING_ORDER_ITEMS));
            row.setQuantity(order.getTotalQuantity());
            row.setUnit(MessageHelper.getMessage(EcommerceConstants.MSG_DEFAULT_UNIT));
            row.setOriginalPrice(order.getOriginalPriceTotal());
            row.setSellerDiscount(order.getSellerDiscountTotal());
            row.setPlatformVoucher(order.getPlatformVoucherTotal());
            row.setPaymentDiscount(order.getPaymentDiscountTotal());
            row.setAfterDiscountPrice(order.getAfterDiscountTotal());
            row.setBuyerPaid(order.getBuyerPaidTotal());
            row.setShippingFeeBuyer(order.getShippingFeeBuyer());
            row.setNetPlatformFee(order.getNetPlatformFee());
            row.setSettlementAmount(order.getSettlementAmount());
            row.setPriceDiff(order.getPriceDiff());
            row.setSettlementDiff(order.getSettlementDiff());
            row.setHasDiscrepancy(Boolean.TRUE.equals(order.getHasDiscrepancy()));
            row.setReconcileStatus(order.getReconcileStatus());
            row.setSourceStatusLabel(buildSourceStatusLabel(order, true, 1, startRowNo));
            row.setSourceTraceLabel(buildSourceTraceLabel(order, null, order.getShippingFeeBuyer()));
            rows.add(row);
            return rows;
        }

        int itemCount = items.size();
        for (int i = 0; i < itemCount; i++) {
            EcomOrderItem item = items.get(i);
            boolean isFirst = (i == 0);
            int currentRowNo = startRowNo + i;

            ReconciliationRowDTO row = new ReconciliationRowDTO();
            row.setRowNo(currentRowNo);
            row.setOrderRecordId(order.getId());
            row.setItemId(item.getId());
            row.setOrderId(order.getOrderId());
            row.setFirstLineOfOrder(isFirst);
            row.setOrderItemCount(itemCount);
            row.setDeliveredDate(deliveredDate);
            row.setProductName(item.getProductName());
            row.setSellerSku(item.getSellerSku());
            row.setCanonicalCode(item.getCanonicalCode());
            row.setQuantity(item.getQuantity());
            row.setUnit(item.getUnit());
            row.setOriginalPrice(item.getSubtotalBeforeDiscount());
            row.setSellerDiscount(item.getSellerDiscount());
            row.setPlatformVoucher(item.getPlatformDiscount());
            row.setPaymentDiscount(item.getPaymentDiscount());
            row.setAfterDiscountPrice(item.getSubtotalAfterDiscount());
            row.setBuyerPaid(item.getItemBuyerPaid());
            row.setShippingFeeBuyer(item.getShippingFeeBuyer());

            BigDecimal itemPriceDiff = item.getSubtotalAfterDiscount()
                    .add(item.getShippingFeeBuyer())
                    .subtract(item.getItemBuyerPaid());
            row.setPriceDiff(itemPriceDiff);

            if (isFirst) {
                row.setNetPlatformFee(order.getNetPlatformFee());
                row.setSettlementAmount(order.getSettlementAmount());
                row.setSettlementDiff(order.getSettlementDiff());
            }

            row.setHasDiscrepancy(Boolean.TRUE.equals(order.getHasDiscrepancy()));
            row.setReconcileStatus(order.getReconcileStatus());
            row.setSourceStatusLabel(buildSourceStatusLabel(order, isFirst, itemCount, startRowNo));
            row.setSourceTraceLabel(buildSourceTraceLabel(order, item.getSourceRowNo(), item.getShippingFeeBuyer()));
            rows.add(row);
        }

        return rows;
    }

    public InvoiceRowDTO toInvoiceRow(EcomOrder order, List<EcomOrderItem> items, int rowNo) {
        InvoiceRowDTO dto = new InvoiceRowDTO();
        dto.setRowNo(rowNo);
        dto.setOrderRecordId(order.getId());
        dto.setOrderId(order.getOrderId());
        dto.setDeliveredDate(toVnDate(order.getDeliveredAt()));
        dto.setBuyerInvoiceName(order.getBuyerInvoiceName());
        dto.setBuyerInvoiceAddress(order.getBuyerInvoiceAddress());
        dto.setBuyerTaxCode(order.getBuyerTaxCode());
        dto.setBuyerVerified(order.getBuyerVerified());
        dto.setReconcileStatus(order.getReconcileStatus());

        StringJoiner productNames = new StringJoiner(" + ");
        StringJoiner skuCodes = new StringJoiner(", ");
        String unit = MessageHelper.getMessage(EcommerceConstants.MSG_DEFAULT_UNIT);
        if (items != null && !items.isEmpty()) {
            unit = items.get(0).getUnit();
            for (EcomOrderItem item : items) {
                productNames.add(item.getProductName());
                if (StringHelper.isNotBlank(item.getCanonicalCode())) {
                    skuCodes.add(item.getCanonicalCode());
                } else if (StringHelper.isNotBlank(item.getSellerSku())) {
                    skuCodes.add(item.getSellerSku());
                }
            }
        }
        dto.setProductName(productNames.toString());
        dto.setCanonicalCode(skuCodes.toString());
        dto.setUnit(unit);
        dto.setQuantity(order.getTotalQuantity());

        BigDecimal refPrice = order.getOriginalPriceTotal().subtract(order.getSellerDiscountTotal());
        dto.setReferencePriceAfterSellerDiscount(refPrice);
        dto.setBuyerPaid(order.getBuyerPaidTotal());
        dto.setPlatformVoucher(order.getPlatformVoucherTotal());
        dto.setTaxBasis(order.getTaxBasis());
        dto.setVatRate(order.getVatRate());
        dto.setAmountBeforeVat(order.getAmountBeforeVat());
        dto.setVatAmount(order.getVatAmount());
        dto.setInvoiceTotalAmount(order.getInvoiceTotalAmount());

        if (order.getAmountBeforeVat() != null && order.getTotalQuantity() != null && order.getTotalQuantity() > 0) {
            BigDecimal unitPrice = order.getAmountBeforeVat()
                    .divide(BigDecimal.valueOf(order.getTotalQuantity()), 2, RoundingMode.HALF_UP);
            dto.setUnitPriceBeforeVat(unitPrice);
        }

        dto.setInvoiceDate(order.getInvoiceDate());
        dto.setInvoiceNumber(order.getInvoiceNumber());
        dto.setInvoiceNote(order.getInvoiceNote());
        dto.setPendingAction(resolvePendingAction(order));
        return dto;
    }

    public String resolvePendingAction(EcomOrder order) {
        boolean missingTaxBasis = StringHelper.isBlank(order.getTaxBasis());
        boolean missingVatRate = !ETaxBasis.NO_VAT.name().equals(order.getTaxBasis()) && order.getVatRate() == null;
        if (missingTaxBasis || missingVatRate) {
            return MessageHelper.getMessage(EcommerceConstants.MSG_INVOICE_PENDING_TAX);
        }
        if (!Boolean.TRUE.equals(order.getBuyerVerified())) {
            return MessageHelper.getMessage(EcommerceConstants.MSG_INVOICE_PENDING_BUYER);
        }
        if (order.getInvoiceDate() == null) {
            return MessageHelper.getMessage(EcommerceConstants.MSG_INVOICE_PENDING_DATE);
        }
        if (StringHelper.isBlank(order.getInvoiceNumber())) {
            return MessageHelper.getMessage(EcommerceConstants.MSG_INVOICE_PENDING_NUMBER);
        }
        return MessageHelper.getMessage(EcommerceConstants.MSG_INVOICE_DONE);
    }

    private String buildSourceStatusLabel(EcomOrder order, boolean isFirstLine, int itemCount, int firstRowNo) {
        if (!isFirstLine) {
            return MessageHelper.getMessage(EcommerceConstants.MSG_STATUS_FEE_AT_ROW, firstRowNo);
        }
        String status = order.getReconcileStatus();
        if (EReconcileStatus.SETTLED.name().equals(status)) {
            String dateStr = "";
            if (order.getSettledAt() != null) {
                dateStr = " " + order.getSettledAt().format(DATE_VN);
            }
            if (itemCount > 1) {
                return MessageHelper.getMessage(EcommerceConstants.MSG_STATUS_SETTLED_MULTI, dateStr);
            }
            return MessageHelper.getMessage(EcommerceConstants.MSG_STATUS_SETTLED, dateStr);
        }
        if (EReconcileStatus.DELIVERED_NO_INCOME.name().equals(status)) {
            if (order.getOriginalPriceTotal().compareTo(BigDecimal.ZERO) == 0) {
                return MessageHelper.getMessage(EcommerceConstants.MSG_STATUS_DELIVERED_ZERO_NO_IN);
            }
            return MessageHelper.getMessage(EcommerceConstants.MSG_STATUS_DELIVERED_NO_IN);
        }
        if (EReconcileStatus.CANCELLED_REFUNDED.name().equals(status)) {
            String dateStr = "";
            if (order.getSettledAt() != null) {
                dateStr = " " + order.getSettledAt().format(DATE_VN);
            }
            return MessageHelper.getMessage(EcommerceConstants.MSG_STATUS_CANCELLED_REFUNDED, dateStr);
        }
        if (EReconcileStatus.CANCELLED_NO_INCOME.name().equals(status)) {
            return MessageHelper.getMessage(EcommerceConstants.MSG_STATUS_CANCELLED_NO_IN);
        }
        return MessageHelper.getMessage(EcommerceConstants.MSG_STATUS_IN_TRANSIT);
    }

    private String buildSourceTraceLabel(EcomOrder order, Integer itemSourceRow, BigDecimal shippingFee) {
        StringJoiner joiner = new StringJoiner(" • ");
        if (itemSourceRow != null) {
            joiner.add(MessageHelper.getMessage(EcommerceConstants.MSG_TRACE_ORDER, itemSourceRow));
        } else if (StringHelper.isNotBlank(order.getOrderSourceRows())) {
            joiner.add(MessageHelper.getMessage(EcommerceConstants.MSG_TRACE_ORDER, order.getOrderSourceRows()));
        }
        if (order.getIncomeSourceRow() != null) {
            joiner.add(MessageHelper.getMessage(EcommerceConstants.MSG_TRACE_INCOME, order.getIncomeSourceRow()));
        }
        if (shippingFee != null && shippingFee.compareTo(BigDecimal.ZERO) > 0) {
            String formattedShip = shippingFee.setScale(0, RoundingMode.HALF_UP).toPlainString();
            joiner.add(MessageHelper.getMessage(EcommerceConstants.MSG_TRACE_SHIPPING, formattedShip));
        }
        return joiner.toString();
    }

    private LocalDate toVnDate(java.time.Instant instant) {
        if (instant == null) {
            return null;
        }
        return instant.atOffset(VN_OFFSET).toLocalDate();
    }
}
