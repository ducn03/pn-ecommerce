package com.premiernuts.ecommerce.features.reconciliation.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.premiernuts.ecommerce.core.constants.CommonConstants;
import com.premiernuts.ecommerce.core.enums.EChannel;
import com.premiernuts.ecommerce.core.enums.EImportFileType;
import com.premiernuts.ecommerce.core.enums.EReconcileStatus;
import com.premiernuts.ecommerce.core.enums.EStatus;
import com.premiernuts.ecommerce.core.enums.ETaxBasis;
import com.premiernuts.ecommerce.core.exception.ErrorCodes;
import com.premiernuts.ecommerce.core.exception.PnException;
import com.premiernuts.ecommerce.core.utils.MessageHelper;
import com.premiernuts.ecommerce.core.utils.StringHelper;
import com.premiernuts.ecommerce.features.reconciliation.constants.EcommerceConstants;
import com.premiernuts.ecommerce.features.reconciliation.dto.BulkTaxUpdateDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ImportBatchDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ImportResultDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.InvoiceRowDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationResponseDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationRowDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationSearchDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationSummaryDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.SaveSkuMappingDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.SkuMappingDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.UpdateInvoiceDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.WithdrawalDTO;
import com.premiernuts.ecommerce.features.reconciliation.exporter.TikTokExcelExporter;
import com.premiernuts.ecommerce.features.reconciliation.mapper.EcommerceMapper;
import com.premiernuts.ecommerce.features.reconciliation.parser.ParsedIncomeRow;
import com.premiernuts.ecommerce.features.reconciliation.parser.ParsedIncomeWorkbook;
import com.premiernuts.ecommerce.features.reconciliation.parser.ParsedOrderRow;
import com.premiernuts.ecommerce.features.reconciliation.parser.ParsedWithdrawalRow;
import com.premiernuts.ecommerce.features.reconciliation.parser.TikTokExcelParser;
import com.premiernuts.ecommerce.features.reconciliation.service.EcommerceService;
import com.premiernuts.ecommerce.jpa.domain.EcomImportBatch;
import com.premiernuts.ecommerce.jpa.domain.EcomOrder;
import com.premiernuts.ecommerce.jpa.domain.EcomOrderItem;
import com.premiernuts.ecommerce.jpa.domain.EcomSkuMapping;
import com.premiernuts.ecommerce.jpa.domain.EcomWithdrawal;
import com.premiernuts.ecommerce.jpa.repository.EcomImportBatchRepository;
import com.premiernuts.ecommerce.jpa.repository.EcomOrderItemRepository;
import com.premiernuts.ecommerce.jpa.repository.EcomOrderRepository;
import com.premiernuts.ecommerce.jpa.repository.EcomOrderSpecification;
import com.premiernuts.ecommerce.jpa.repository.EcomSkuMappingRepository;
import com.premiernuts.ecommerce.jpa.repository.EcomWithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

@Service
@RequiredArgsConstructor
public class EcommerceServiceImpl implements EcommerceService {

    private static final ZoneOffset VN_OFFSET = ZoneOffset.ofHours(CommonConstants.VN_TIMEZONE_OFFSET_HOURS);

    private final EcomOrderRepository orderRepository;
    private final EcomOrderItemRepository orderItemRepository;
    private final EcomSkuMappingRepository skuMappingRepository;
    private final EcomImportBatchRepository importBatchRepository;
    private final EcomWithdrawalRepository withdrawalRepository;
    private final TikTokExcelParser tikTokExcelParser;
    private final TikTokExcelExporter tikTokExcelExporter;
    private final EcommerceMapper ecommerceMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public ImportResultDTO importTikTokFiles(
            MultipartFile orderFile,
            MultipartFile incomeFile,
            Long companyId,
            Long userId,
            String username
    ) {
        String channel = EChannel.TIKTOK_SHOP.name();
        Map<String, EcomSkuMapping> skuMap = loadSkuMappingLookup(companyId, channel);

        ImportResultDTO result = new ImportResultDTO();
        result.setChannel(channel);

        int discrepancyTotal = 0;

        if (orderFile != null && !orderFile.isEmpty()) {
            List<ParsedOrderRow> parsedOrders;
            try {
                parsedOrders = tikTokExcelParser.parseOrderSkuList(orderFile.getInputStream());
            } catch (PnException e) {
                throw e;
            } catch (Exception e) {
                throw new PnException(ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED, e.getMessage());
            }

            EcomImportBatch orderBatch = new EcomImportBatch();
            orderBatch.setCompanyId(companyId);
            orderBatch.setChannel(channel);
            orderBatch.setFileType(EImportFileType.ORDER_SKU_LIST.name());
            orderBatch.setFileName(resolveFileName(orderFile.getOriginalFilename(), EcommerceConstants.DEFAULT_ORDER_FILENAME));
            orderBatch.setTotalRows(parsedOrders.size());
            orderBatch.setUploadedBy(userId);
            orderBatch.setUploadedByName(username);
            orderBatch = importBatchRepository.save(orderBatch);

            Map<String, List<ParsedOrderRow>> groupedByOrder = new LinkedHashMap<>();
            LocalDate minDate = null;
            LocalDate maxDate = null;
            for (ParsedOrderRow row : parsedOrders) {
                groupedByOrder.computeIfAbsent(row.getOrderId(), k -> new ArrayList<>()).add(row);
                LocalDate refDate = toVnDate(row.getDeliveredAt());
                if (refDate == null) {
                    refDate = toVnDate(row.getCreatedAt());
                }
                if (refDate != null) {
                    if (minDate == null || refDate.isBefore(minDate)) {
                        minDate = refDate;
                    }
                    if (maxDate == null || refDate.isAfter(maxDate)) {
                        maxDate = refDate;
                    }
                }
            }

            int inserted = 0;
            int updated = 0;
            int disc = 0;

            for (Map.Entry<String, List<ParsedOrderRow>> entry : groupedByOrder.entrySet()) {
                String orderId = entry.getKey();
                List<ParsedOrderRow> rows = entry.getValue();
                ParsedOrderRow first = rows.get(0);

                Optional<EcomOrder> existingOpt = orderRepository.findByCompanyIdAndChannelAndOrderId(companyId, channel, orderId);
                EcomOrder order;
                if (existingOpt.isPresent()) {
                    order = existingOpt.get();
                    updated++;
                } else {
                    order = new EcomOrder();
                    order.setCompanyId(companyId);
                    order.setChannel(channel);
                    order.setOrderId(orderId);
                    inserted++;
                }

                order.setOrderStatus(first.getOrderStatus());
                order.setOrderSubstatus(first.getOrderSubstatus());
                order.setCancelReturnType(first.getCancelReturnType());
                order.setCancelReason(first.getCancelReason());
                order.setOrderCreatedAt(first.getCreatedAt());
                order.setDeliveredAt(first.getDeliveredAt());
                order.setCancelledAt(first.getCancelledAt());
                order.setShippingProvider(first.getShippingProvider());
                order.setTrackingId(first.getTrackingId());
                order.setPaymentMethod(first.getPaymentMethod());
                order.setOrderChannel(first.getOrderChannel());
                order.setCreatorHandle(first.getCreatorHandle());
                order.setOrderBatchId(orderBatch.getId());

                int totalQty = 0;
                BigDecimal sumOrig = BigDecimal.ZERO;
                BigDecimal sumSellerDisc = BigDecimal.ZERO;
                BigDecimal sumPlatformDisc = BigDecimal.ZERO;
                BigDecimal sumPaymentDisc = BigDecimal.ZERO;
                BigDecimal sumAfterDisc = BigDecimal.ZERO;
                StringJoiner rowNos = new StringJoiner(",");

                // TikTok lặp lại Order Amount & Shipping Fee After Discount trên mỗi dòng SKU cùng đơn
                BigDecimal orderShippingBuyer = first.getShippingFeeAfterDiscount();
                BigDecimal orderBuyerPaid = first.getOrderAmount();
                BigDecimal orderRefund = first.getOrderRefundAmount();

                for (ParsedOrderRow r : rows) {
                    totalQty += r.getQuantity();
                    sumOrig = sumOrig.add(r.getSubtotalBeforeDiscount());
                    sumSellerDisc = sumSellerDisc.add(r.getSellerDiscount());
                    sumPlatformDisc = sumPlatformDisc.add(r.getPlatformDiscount());
                    sumPaymentDisc = sumPaymentDisc.add(r.getPaymentPlatformDiscount());
                    BigDecimal lineAfter = r.getSubtotalBeforeDiscount()
                            .subtract(r.getSellerDiscount())
                            .subtract(r.getPlatformDiscount())
                            .subtract(r.getPaymentPlatformDiscount());
                    sumAfterDisc = sumAfterDisc.add(lineAfter);
                    rowNos.add(String.valueOf(r.getSourceRowNo()));
                }

                order.setTotalQuantity(totalQty);
                order.setOriginalPriceTotal(sumOrig);
                order.setSellerDiscountTotal(sumSellerDisc);
                order.setPlatformVoucherTotal(sumPlatformDisc);
                order.setPaymentDiscountTotal(sumPaymentDisc);
                order.setAfterDiscountTotal(sumAfterDisc);
                order.setShippingFeeBuyer(orderShippingBuyer);
                order.setBuyerPaidTotal(orderBuyerPaid);
                order.setOrderRefundAmount(orderRefund);
                order.setOrderSourceRows(rowNos.toString());

                recalculateReconciliation(order);
                recalculateInvoiceTax(order);
                order = orderRepository.save(order);

                // Cập nhật chi tiết SKU của đơn
                orderItemRepository.deleteAllByOrderRecordId(order.getId());
                for (int i = 0; i < rows.size(); i++) {
                    ParsedOrderRow r = rows.get(i);
                    EcomOrderItem item = new EcomOrderItem();
                    item.setOrderRecordId(order.getId());
                    item.setCompanyId(companyId);
                    item.setChannel(channel);
                    item.setOrderId(orderId);
                    item.setLineNo(i + 1);
                    item.setPlatformSkuId(r.getPlatformSkuId());
                    item.setSellerSku(r.getSellerSku());

                    EcomSkuMapping mapping = findSkuMapping(skuMap, r.getSellerSku());
                    if (mapping != null) {
                        item.setCanonicalCode(mapping.getCanonicalCode());
                        item.setProductName(mapping.getCanonicalName());
                        item.setUnit(mapping.getUnit());
                    } else {
                        item.setCanonicalCode(r.getSellerSku());
                        item.setProductName(resolveFallbackProductName(r.getProductName(), r.getVariation()));
                        item.setUnit(MessageHelper.getMessage(EcommerceConstants.MSG_DEFAULT_UNIT));
                    }

                    item.setVariation(r.getVariation());
                    item.setQuantity(r.getQuantity());
                    item.setReturnQuantity(r.getReturnQuantity());
                    item.setUnitOriginalPrice(r.getUnitOriginalPrice());
                    item.setSubtotalBeforeDiscount(r.getSubtotalBeforeDiscount());
                    item.setSellerDiscount(r.getSellerDiscount());
                    item.setPlatformDiscount(r.getPlatformDiscount());
                    item.setPaymentDiscount(r.getPaymentPlatformDiscount());

                    BigDecimal lineAfter = r.getSubtotalBeforeDiscount()
                            .subtract(r.getSellerDiscount())
                            .subtract(r.getPlatformDiscount())
                            .subtract(r.getPaymentPlatformDiscount());
                    item.setSubtotalAfterDiscount(lineAfter);

                    if (rows.size() == 1) {
                        item.setShippingFeeBuyer(orderShippingBuyer);
                        item.setItemBuyerPaid(orderBuyerPaid);
                    } else if (i == 0) {
                        item.setShippingFeeBuyer(orderShippingBuyer);
                        item.setItemBuyerPaid(lineAfter.add(orderShippingBuyer));
                    } else {
                        item.setShippingFeeBuyer(BigDecimal.ZERO);
                        item.setItemBuyerPaid(lineAfter);
                    }
                    item.setSourceRowNo(r.getSourceRowNo());
                    orderItemRepository.save(item);
                }

                if (Boolean.TRUE.equals(order.getHasDiscrepancy())) {
                    disc++;
                }
            }

            orderBatch.setPeriodFrom(minDate);
            orderBatch.setPeriodTo(maxDate);
            orderBatch.setInsertedCount(inserted);
            orderBatch.setUpdatedCount(updated);
            orderBatch.setDiscrepancyCount(disc);
            orderBatch.setSummaryNote(MessageHelper.getMessage(
                    EcommerceConstants.MSG_IMPORT_ORDER_SUMMARY,
                    groupedByOrder.size(), parsedOrders.size(), inserted, updated
            ));
            importBatchRepository.save(orderBatch);

            result.setOrderRowsProcessed(parsedOrders.size());
            result.setOrderInserted(inserted);
            result.setOrderUpdated(updated);
            discrepancyTotal = disc;
        }

        if (incomeFile != null && !incomeFile.isEmpty()) {
            ParsedIncomeWorkbook parsedWb;
            try {
                parsedWb = tikTokExcelParser.parseIncomeWorkbook(incomeFile.getInputStream());
            } catch (PnException e) {
                throw e;
            } catch (Exception e) {
                throw new PnException(ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED, e.getMessage());
            }

            List<ParsedIncomeRow> incomeRows = parsedWb.getIncomeRows();
            EcomImportBatch incomeBatch = new EcomImportBatch();
            incomeBatch.setCompanyId(companyId);
            incomeBatch.setChannel(channel);
            incomeBatch.setFileType(EImportFileType.INCOME.name());
            incomeBatch.setFileName(resolveFileName(incomeFile.getOriginalFilename(), EcommerceConstants.DEFAULT_INCOME_FILENAME));
            incomeBatch.setTotalRows(incomeRows.size());
            incomeBatch.setUploadedBy(userId);
            incomeBatch.setUploadedByName(username);
            incomeBatch = importBatchRepository.save(incomeBatch);

            LocalDate minDate = null;
            LocalDate maxDate = null;
            int matched = 0;
            int insertedFromIncome = 0;
            int disc = 0;

            for (ParsedIncomeRow inc : incomeRows) {
                if (inc.getSettledDate() != null) {
                    if (minDate == null || inc.getSettledDate().isBefore(minDate)) {
                        minDate = inc.getSettledDate();
                    }
                    if (maxDate == null || inc.getSettledDate().isAfter(maxDate)) {
                        maxDate = inc.getSettledDate();
                    }
                }

                Optional<EcomOrder> existingOpt = orderRepository.findByCompanyIdAndChannelAndOrderId(companyId, channel, inc.getOrderId());
                EcomOrder order;
                if (existingOpt.isPresent()) {
                    order = existingOpt.get();
                    matched++;
                } else {
                    order = new EcomOrder();
                    order.setCompanyId(companyId);
                    order.setChannel(channel);
                    order.setOrderId(inc.getOrderId());
                    order.setOriginalPriceTotal(inc.getSubtotalBeforeDiscount());
                    order.setSellerDiscountTotal(inc.getSellerDiscount().abs());
                    order.setPlatformVoucherTotal(inc.getPlatformDiscount().abs());
                    order.setAfterDiscountTotal(inc.getSubtotalAfterSellerDiscount().subtract(inc.getPlatformDiscount().abs()));
                    order.setBuyerPaidTotal(inc.getBuyerPaid());
                    insertedFromIncome++;
                }

                order.setHasIncome(Boolean.TRUE);
                order.setSettledAt(inc.getSettledDate());
                order.setIncomeTotalRevenue(inc.getTotalRevenue());
                order.setIncomeRefundAfterDiscount(inc.getRefundAfterSellerDiscount().abs());
                // Đảo dấu Tổng phí từ Income sang Phí sàn ròng (dương = phí bị trừ, âm = khoản cộng ròng)
                order.setNetPlatformFee(inc.getTotalFees().negate());
                order.setSettlementAmount(inc.getSettlementAmount());
                order.setIncomeSourceRow(inc.getSourceRowNo());
                order.setIncomeBatchId(incomeBatch.getId());
                order.setFeesDetailJson(serializeFees(inc.getFeeBreakdown()));

                recalculateReconciliation(order);
                recalculateInvoiceTax(order);
                order = orderRepository.save(order);

                if (Boolean.TRUE.equals(order.getHasDiscrepancy())) {
                    disc++;
                }
            }

            // Upsert Lịch sử rút tiền (nếu có)
            int withdrawalCount = 0;
            for (ParsedWithdrawalRow wr : parsedWb.getWithdrawalRows()) {
                Optional<EcomWithdrawal> existingW = withdrawalRepository.findByCompanyIdAndChannelAndReferenceId(
                        companyId, channel, wr.getReferenceId()
                );
                EcomWithdrawal w;
                if (existingW.isPresent()) {
                    w = existingW.get();
                } else {
                    w = new EcomWithdrawal();
                    w.setCompanyId(companyId);
                    w.setChannel(channel);
                    w.setReferenceId(wr.getReferenceId());
                }
                w.setTxType(wr.getTxType());
                w.setRequestedAt(wr.getRequestedAt());
                w.setSucceededAt(wr.getSucceededAt());
                w.setAmount(wr.getAmount());
                w.setTxStatus(wr.getTxStatus());
                w.setBankAccountMasked(wr.getBankAccountMasked());
                w.setImportBatchId(incomeBatch.getId());
                withdrawalRepository.save(w);
                withdrawalCount++;
            }

            incomeBatch.setPeriodFrom(minDate);
            incomeBatch.setPeriodTo(maxDate);
            incomeBatch.setInsertedCount(insertedFromIncome);
            incomeBatch.setUpdatedCount(matched);
            incomeBatch.setDiscrepancyCount(disc);
            incomeBatch.setSummaryNote(MessageHelper.getMessage(
                    EcommerceConstants.MSG_IMPORT_INCOME_SUMMARY,
                    matched, insertedFromIncome, withdrawalCount
            ));
            importBatchRepository.save(incomeBatch);

            result.setIncomeRowsProcessed(incomeRows.size());
            result.setIncomeMatched(matched);
            result.setWithdrawalRowsProcessed(withdrawalCount);
            discrepancyTotal = disc;
        }

        result.setDiscrepancyOrders(discrepancyTotal);
        result.setMessage(MessageHelper.getMessage(EcommerceConstants.MSG_IMPORT_SUCCESS));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ImportBatchDTO> getImportBatches(Long companyId) {
        List<EcomImportBatch> batches = importBatchRepository.findTop50ByCompanyIdOrderByCreatedAtDesc(companyId);
        List<ImportBatchDTO> dtos = new ArrayList<>();
        for (EcomImportBatch b : batches) {
            dtos.add(ecommerceMapper.toBatchDTO(b));
        }
        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationResponseDTO getReconciliation(Long companyId, ReconciliationSearchDTO search) {
        List<EcomOrder> orders = queryOrders(companyId, search);
        Map<Long, List<EcomOrderItem>> itemsByOrder = loadItemsMap(orders);

        ReconciliationSummaryDTO summary = new ReconciliationSummaryDTO();
        List<ReconciliationRowDTO> rows = new ArrayList<>();
        int rowNo = 1;

        for (EcomOrder order : orders) {
            summary.setTotalOrders(summary.getTotalOrders() + 1);
            if (Boolean.TRUE.equals(order.getHasDiscrepancy())) {
                summary.setDiscrepancyOrders(summary.getDiscrepancyOrders() + 1);
            }

            String st = order.getReconcileStatus();
            boolean isDelivered = EReconcileStatus.SETTLED.name().equals(st)
                    || EReconcileStatus.DELIVERED_NO_INCOME.name().equals(st);

            if (EReconcileStatus.SETTLED.name().equals(st)) {
                summary.setDeliveredOrders(summary.getDeliveredOrders() + 1);
                summary.setSettledOrders(summary.getSettledOrders() + 1);
            } else if (EReconcileStatus.DELIVERED_NO_INCOME.name().equals(st)) {
                summary.setDeliveredOrders(summary.getDeliveredOrders() + 1);
                summary.setPendingIncomeOrders(summary.getPendingIncomeOrders() + 1);
            } else if (EReconcileStatus.CANCELLED_REFUNDED.name().equals(st)
                    || EReconcileStatus.CANCELLED_NO_INCOME.name().equals(st)) {
                summary.setCancelledOrders(summary.getCancelledOrders() + 1);
            }

            if (isDelivered) {
                summary.setDeliveredQuantity(summary.getDeliveredQuantity() + order.getTotalQuantity());
                summary.setOriginalPriceTotal(summary.getOriginalPriceTotal().add(order.getOriginalPriceTotal()));
                summary.setSellerDiscountTotal(summary.getSellerDiscountTotal().add(order.getSellerDiscountTotal()));
                summary.setPlatformVoucherTotal(summary.getPlatformVoucherTotal().add(order.getPlatformVoucherTotal()));
                summary.setPaymentDiscountTotal(summary.getPaymentDiscountTotal().add(order.getPaymentDiscountTotal()));
                summary.setAfterDiscountTotal(summary.getAfterDiscountTotal().add(order.getAfterDiscountTotal()));
                summary.setBuyerPaidTotal(summary.getBuyerPaidTotal().add(order.getBuyerPaidTotal()));
                if (order.getNetPlatformFee() != null) {
                    summary.setNetPlatformFeeTotal(summary.getNetPlatformFeeTotal().add(order.getNetPlatformFee()));
                }
                if (order.getSettlementAmount() != null) {
                    summary.setSettlementAmountTotal(summary.getSettlementAmountTotal().add(order.getSettlementAmount()));
                }
            }

            List<EcomOrderItem> items = itemsByOrder.get(order.getId());
            List<ReconciliationRowDTO> mappedRows = ecommerceMapper.toReconciliationRows(order, items, rowNo);
            rows.addAll(mappedRows);
            rowNo += mappedRows.size();
        }

        ReconciliationResponseDTO response = new ReconciliationResponseDTO();
        response.setSummary(summary);
        response.setRows(rows);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceRowDTO> getInvoices(Long companyId, ReconciliationSearchDTO search) {
        List<EcomOrder> orders = queryOrders(companyId, search);
        Map<Long, List<EcomOrderItem>> itemsByOrder = loadItemsMap(orders);

        List<InvoiceRowDTO> invoices = new ArrayList<>();
        int rowNo = 1;
        for (EcomOrder order : orders) {
            String st = order.getReconcileStatus();
            boolean eligibleForInvoice = EReconcileStatus.SETTLED.name().equals(st)
                    || EReconcileStatus.DELIVERED_NO_INCOME.name().equals(st);
            if (!eligibleForInvoice) {
                continue;
            }
            invoices.add(ecommerceMapper.toInvoiceRow(order, itemsByOrder.get(order.getId()), rowNo++));
        }
        return invoices;
    }

    @Override
    @Transactional
    public InvoiceRowDTO updateInvoice(Long orderRecordId, UpdateInvoiceDTO request) {
        Optional<EcomOrder> orderOpt = orderRepository.findById(orderRecordId);
        if (orderOpt.isEmpty()) {
            throw new PnException(ErrorCodes.NOT_FOUND.ORDER_NOT_FOUND);
        }
        EcomOrder order = orderOpt.get();

        order.setBuyerInvoiceName(StringHelper.trimToNull(request.getBuyerInvoiceName()));
        order.setBuyerInvoiceAddress(StringHelper.trimToNull(request.getBuyerInvoiceAddress()));
        order.setBuyerTaxCode(StringHelper.trimToNull(request.getBuyerTaxCode()));
        if (request.getBuyerVerified() != null) {
            order.setBuyerVerified(request.getBuyerVerified());
        }
        if (StringHelper.isNotBlank(request.getTaxBasis())) {
            order.setTaxBasis(StringHelper.toUpperCase(request.getTaxBasis()));
        } else {
            order.setTaxBasis(null);
        }
        order.setVatRate(request.getVatRate());
        order.setInvoiceDate(request.getInvoiceDate());
        order.setInvoiceNumber(StringHelper.trimToNull(request.getInvoiceNumber()));
        order.setInvoiceNote(StringHelper.trimToNull(request.getInvoiceNote()));

        recalculateInvoiceTax(order);
        order = orderRepository.save(order);

        List<EcomOrderItem> items = orderItemRepository.findAllByOrderRecordIdOrderByLineNoAsc(order.getId());
        return ecommerceMapper.toInvoiceRow(order, items, 1);
    }

    @Override
    @Transactional
    public int bulkUpdateTax(BulkTaxUpdateDTO request) {
        List<EcomOrder> orders = orderRepository.findAllByIdIn(request.getOrderRecordIds());
        String basis = StringHelper.toUpperCase(request.getTaxBasis());
        BigDecimal rate = request.getVatRate();
        if (ETaxBasis.NO_VAT.name().equals(basis)) {
            rate = BigDecimal.ZERO;
        }
        for (EcomOrder order : orders) {
            order.setTaxBasis(basis);
            order.setVatRate(rate);
            recalculateInvoiceTax(order);
        }
        orderRepository.saveAll(orders);
        return orders.size();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportTikTokWorkbook(Long companyId, ReconciliationSearchDTO search) {
        ReconciliationResponseDTO reconciliation = getReconciliation(companyId, search);
        List<InvoiceRowDTO> invoices = getInvoices(companyId, search);
        return tikTokExcelExporter.exportWorkbook(reconciliation, invoices);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkuMappingDTO> getSkuMappings(Long companyId, String channel) {
        String resolvedChannel = resolveChannel(channel);
        List<EcomSkuMapping> list = skuMappingRepository
                .findAllByCompanyIdAndChannelOrderByCanonicalCodeAscSellerSkuAsc(companyId, resolvedChannel);
        List<SkuMappingDTO> dtos = new ArrayList<>();
        for (EcomSkuMapping item : list) {
            dtos.add(ecommerceMapper.toSkuMappingDTO(item));
        }
        return dtos;
    }

    @Override
    @Transactional
    public SkuMappingDTO createSkuMapping(Long companyId, SaveSkuMappingDTO request) {
        String channel = resolveChannel(request.getChannel());
        String sellerSku = StringHelper.toUpperCase(request.getSellerSku());

        Optional<EcomSkuMapping> existingOpt = skuMappingRepository
                .findByCompanyIdAndChannelAndSellerSku(companyId, channel, sellerSku);
        EcomSkuMapping entity;
        if (existingOpt.isPresent()) {
            entity = existingOpt.get();
        } else {
            entity = new EcomSkuMapping();
            entity.setCompanyId(companyId);
            entity.setChannel(channel);
            entity.setSellerSku(sellerSku);
        }

        applySkuMappingFields(entity, request, sellerSku);
        entity.setStatus(EStatus.ACTIVE.name());
        entity = skuMappingRepository.save(entity);
        return ecommerceMapper.toSkuMappingDTO(entity);
    }

    @Override
    @Transactional
    public SkuMappingDTO updateSkuMapping(Long id, SaveSkuMappingDTO request) {
        Optional<EcomSkuMapping> mappingOpt = skuMappingRepository.findById(id);
        if (mappingOpt.isEmpty()) {
            throw new PnException(ErrorCodes.NOT_FOUND.SKU_MAPPING_NOT_FOUND);
        }
        EcomSkuMapping entity = mappingOpt.get();
        String sellerSku = StringHelper.toUpperCase(request.getSellerSku());
        entity.setSellerSku(sellerSku);
        applySkuMappingFields(entity, request, sellerSku);
        entity = skuMappingRepository.save(entity);
        return ecommerceMapper.toSkuMappingDTO(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WithdrawalDTO> getWithdrawals(Long companyId, String channel) {
        String resolvedChannel = resolveChannel(channel);
        List<EcomWithdrawal> list = withdrawalRepository
                .findAllByCompanyIdAndChannelOrderByRequestedAtDescIdDesc(companyId, resolvedChannel);
        List<WithdrawalDTO> dtos = new ArrayList<>();
        for (EcomWithdrawal w : list) {
            dtos.add(ecommerceMapper.toWithdrawalDTO(w));
        }
        return dtos;
    }

    private void applySkuMappingFields(EcomSkuMapping entity, SaveSkuMappingDTO request, String sellerSku) {
        if (StringHelper.isNotBlank(request.getCanonicalCode())) {
            entity.setCanonicalCode(StringHelper.toUpperCase(request.getCanonicalCode()));
        } else {
            entity.setCanonicalCode(sellerSku);
        }
        entity.setCanonicalName(StringHelper.trim(request.getCanonicalName()));
        if (StringHelper.isNotBlank(request.getUnit())) {
            entity.setUnit(StringHelper.trim(request.getUnit()));
        } else {
            entity.setUnit(MessageHelper.getMessage(EcommerceConstants.MSG_DEFAULT_UNIT));
        }
        entity.setDefaultVatRate(request.getDefaultVatRate());
        entity.setNote(StringHelper.trimToNull(request.getNote()));
    }

    private void recalculateReconciliation(EcomOrder order) {
        // 1. Lệch giá / voucher: O = K + VC - L
        BigDecimal priceDiff = order.getAfterDiscountTotal()
                .add(order.getShippingFeeBuyer())
                .subtract(order.getBuyerPaidTotal());
        order.setPriceDiff(priceDiff);

        // 2. Xác định trạng thái nguồn
        boolean isCancelled = isCancelledOrder(order);
        boolean hasIncome = Boolean.TRUE.equals(order.getHasIncome());

        if (isCancelled) {
            if (hasIncome) {
                order.setReconcileStatus(EReconcileStatus.CANCELLED_REFUNDED.name());
            } else {
                order.setReconcileStatus(EReconcileStatus.CANCELLED_NO_INCOME.name());
            }
        } else if (hasIncome) {
            order.setReconcileStatus(EReconcileStatus.SETTLED.name());
        } else if (order.getDeliveredAt() != null || isDeliveredStatus(order.getOrderStatus(), order.getOrderSubstatus())) {
            order.setReconcileStatus(EReconcileStatus.DELIVERED_NO_INCOME.name());
        } else {
            order.setReconcileStatus(EReconcileStatus.IN_TRANSIT.name());
        }

        // 3. Lệch quyết toán (chỉ tính khi đã có file Income): P = G - H - refund - M - N
        if (hasIncome && order.getNetPlatformFee() != null && order.getSettlementAmount() != null) {
            BigDecimal settlementDiff = order.getOriginalPriceTotal()
                    .subtract(order.getSellerDiscountTotal())
                    .subtract(order.getIncomeRefundAfterDiscount())
                    .subtract(order.getNetPlatformFee())
                    .subtract(order.getSettlementAmount());
            order.setSettlementDiff(settlementDiff);
        } else {
            order.setSettlementDiff(null);
        }

        boolean priceHasDiff = priceDiff.compareTo(BigDecimal.ZERO) != 0;
        boolean settlementHasDiff = order.getSettlementDiff() != null
                && order.getSettlementDiff().compareTo(BigDecimal.ZERO) != 0;
        order.setHasDiscrepancy(priceHasDiff || settlementHasDiff);
    }

    private void recalculateInvoiceTax(EcomOrder order) {
        String basis = order.getTaxBasis();
        if (StringHelper.isBlank(basis)) {
            order.setAmountBeforeVat(null);
            order.setVatAmount(null);
            order.setInvoiceTotalAmount(null);
            return;
        }

        BigDecimal refPrice = order.getOriginalPriceTotal().subtract(order.getSellerDiscountTotal());

        if (ETaxBasis.NO_VAT.name().equals(basis)) {
            order.setAmountBeforeVat(refPrice.setScale(0, RoundingMode.HALF_UP));
            order.setVatAmount(BigDecimal.ZERO);
            order.setInvoiceTotalAmount(refPrice.setScale(0, RoundingMode.HALF_UP));
            return;
        }

        BigDecimal vatRate = order.getVatRate();
        if (vatRate == null) {
            order.setAmountBeforeVat(null);
            order.setVatAmount(null);
            order.setInvoiceTotalAmount(null);
            return;
        }

        if (ETaxBasis.VAT_INCLUDED.name().equals(basis)) {
            BigDecimal divisor = BigDecimal.ONE.add(vatRate);
            BigDecimal beforeVat = refPrice.divide(divisor, 0, RoundingMode.HALF_UP);
            BigDecimal vat = refPrice.subtract(beforeVat).setScale(0, RoundingMode.HALF_UP);
            order.setAmountBeforeVat(beforeVat);
            order.setVatAmount(vat);
            order.setInvoiceTotalAmount(beforeVat.add(vat));
        } else if (ETaxBasis.VAT_EXCLUDED.name().equals(basis)) {
            BigDecimal beforeVat = refPrice.setScale(0, RoundingMode.HALF_UP);
            BigDecimal vat = beforeVat.multiply(vatRate).setScale(0, RoundingMode.HALF_UP);
            order.setAmountBeforeVat(beforeVat);
            order.setVatAmount(vat);
            order.setInvoiceTotalAmount(beforeVat.add(vat));
        }
    }

    private boolean isCancelledOrder(EcomOrder order) {
        String st = StringHelper.toLowerCase(order.getOrderStatus());
        String sub = StringHelper.toLowerCase(order.getOrderSubstatus());
        String cancelType = StringHelper.toLowerCase(order.getCancelReturnType());
        return st.contains(EcommerceConstants.KW_CANCEL_VI) || st.contains(EcommerceConstants.KW_CANCEL_EN)
                || sub.contains(EcommerceConstants.KW_CANCEL_VI) || sub.contains(EcommerceConstants.KW_CANCEL_EN)
                || cancelType.contains(EcommerceConstants.KW_CANCEL_EN)
                || order.getCancelledAt() != null;
    }

    private boolean isDeliveredStatus(String status, String substatus) {
        String st = StringHelper.toLowerCase(status);
        String sub = StringHelper.toLowerCase(substatus);
        return st.contains(EcommerceConstants.KW_COMPLETED_VI) || st.contains(EcommerceConstants.KW_COMPLETED_EN)
                || sub.contains(EcommerceConstants.KW_DELIVERED_VI) || sub.contains(EcommerceConstants.KW_DELIVERED_EN)
                || sub.contains(EcommerceConstants.KW_COMPLETED_VI);
    }

    private List<EcomOrder> queryOrders(Long companyId, ReconciliationSearchDTO search) {
        String channel = resolveChannel(search.getChannel());
        Sort sort = Sort.by(
                Sort.Direction.DESC,
                EcommerceConstants.SORT_DELIVERED_AT,
                EcommerceConstants.SORT_ORDER_CREATED_AT,
                EcommerceConstants.SORT_ID
        );
        return orderRepository.findAll(EcomOrderSpecification.filter(companyId, channel, search), sort);
    }

    private Map<Long, List<EcomOrderItem>> loadItemsMap(List<EcomOrder> orders) {
        Map<Long, List<EcomOrderItem>> map = new HashMap<>();
        if (orders.isEmpty()) {
            return map;
        }
        List<Long> orderIds = new ArrayList<>();
        for (EcomOrder o : orders) {
            orderIds.add(o.getId());
        }
        List<EcomOrderItem> allItems = orderItemRepository.findAllByOrderRecordIdInOrderByOrderRecordIdAscLineNoAsc(orderIds);
        for (EcomOrderItem item : allItems) {
            map.computeIfAbsent(item.getOrderRecordId(), k -> new ArrayList<>()).add(item);
        }
        return map;
    }

    private Map<String, EcomSkuMapping> loadSkuMappingLookup(Long companyId, String channel) {
        Map<String, EcomSkuMapping> map = new HashMap<>();
        List<EcomSkuMapping> list = skuMappingRepository
                .findAllByCompanyIdAndChannelOrderByCanonicalCodeAscSellerSkuAsc(companyId, channel);
        for (EcomSkuMapping m : list) {
            map.put(StringHelper.toUpperCase(m.getSellerSku()), m);
        }
        return map;
    }

    private EcomSkuMapping findSkuMapping(Map<String, EcomSkuMapping> skuMap, String sellerSku) {
        if (StringHelper.isBlank(sellerSku)) {
            return null;
        }
        return skuMap.get(StringHelper.toUpperCase(sellerSku));
    }

    private String resolveFallbackProductName(String rawName, String variation) {
        String name = StringHelper.trim(rawName);
        if (name.length() > 70) {
            name = name.substring(0, 70);
        }
        if (StringHelper.isNotBlank(variation)) {
            return name + " (" + StringHelper.trim(variation) + ")";
        }
        return name;
    }

    private String resolveChannel(String channel) {
        if (StringHelper.isBlank(channel)) {
            return EChannel.TIKTOK_SHOP.name();
        }
        return StringHelper.toUpperCase(channel);
    }

    private String resolveFileName(String original, String fallback) {
        if (StringHelper.isNotBlank(original)) {
            return StringHelper.trim(original);
        }
        return fallback;
    }

    private LocalDate toVnDate(java.time.Instant instant) {
        if (instant == null) {
            return null;
        }
        return instant.atOffset(VN_OFFSET).toLocalDate();
    }

    private String serializeFees(Map<String, BigDecimal> fees) {
        if (fees == null || fees.isEmpty()) {
            return EcommerceConstants.EMPTY_JSON;
        }
        try {
            return objectMapper.writeValueAsString(fees);
        } catch (Exception e) {
            return EcommerceConstants.EMPTY_JSON;
        }
    }
}
