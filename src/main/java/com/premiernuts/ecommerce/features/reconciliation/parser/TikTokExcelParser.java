package com.premiernuts.ecommerce.features.reconciliation.parser;

import com.premiernuts.ecommerce.core.exception.ErrorCodes;
import com.premiernuts.ecommerce.core.exception.PnException;
import com.premiernuts.ecommerce.core.utils.StringHelper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class TikTokExcelParser {

    private static final ZoneOffset VN_OFFSET = ZoneOffset.ofHours(7);
    private static final DateTimeFormatter DT_DMY_HMS = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter DT_YMD_HMS = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    private static final DateTimeFormatter D_YMD_SLASH = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final DateTimeFormatter D_DMY_SLASH = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter D_ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    public List<ParsedOrderRow> parseOrderSkuList(InputStream inputStream) {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheet("OrderSKUList");
            if (sheet == null && workbook.getNumberOfSheets() > 0) {
                sheet = workbook.getSheetAt(0);
            }
            if (sheet == null) {
                throw new PnException(ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED);
            }

            DataFormatter formatter = new DataFormatter();
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new PnException(ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED);
            }

            Map<String, Integer> colMap = buildHeaderMap(headerRow, formatter);
            if (!colMap.containsKey("order id")) {
                throw new PnException(
                        ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED,
                        "File Đơn hàng không đúng mẫu TikTok (thiếu cột 'Order ID')."
                );
            }

            List<ParsedOrderRow> results = new ArrayList<>();
            int lastRow = sheet.getLastRowNum();
            for (int r = 1; r <= lastRow; r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                String orderId = readString(row, colMap, "order id", formatter);
                if (StringHelper.isBlank(orderId)) {
                    continue;
                }
                // Bỏ qua dòng mô tả cột của TikTok (dòng 2: "Platform unique order ID.")
                if (!isNumericOrderId(orderId)) {
                    continue;
                }

                ParsedOrderRow item = new ParsedOrderRow();
                item.setSourceRowNo(r + 1);
                item.setOrderId(orderId);
                item.setOrderStatus(readString(row, colMap, "order status", formatter));
                item.setOrderSubstatus(readString(row, colMap, "order substatus", formatter));
                item.setCancelReturnType(readString(row, colMap, "cancelation/return type", formatter));
                item.setCancelReason(readString(row, colMap, "cancel reason", formatter));
                item.setPlatformSkuId(readString(row, colMap, "sku id", formatter));
                item.setSellerSku(readString(row, colMap, "seller sku", formatter));
                item.setProductName(readString(row, colMap, "product name", formatter));
                item.setVariation(readString(row, colMap, "variation", formatter));
                item.setQuantity(readInt(row, colMap, "quantity", formatter));
                item.setReturnQuantity(readInt(row, colMap, "sku quantity of return", formatter));
                item.setUnitOriginalPrice(readDecimal(row, colMap, "sku unit original price", formatter));
                item.setSubtotalBeforeDiscount(readDecimal(row, colMap, "sku subtotal before discount", formatter));
                item.setPlatformDiscount(readDecimal(row, colMap, "sku platform discount", formatter));
                item.setSellerDiscount(readDecimal(row, colMap, "sku seller discount", formatter));
                item.setSubtotalAfterDiscount(readDecimal(row, colMap, "sku subtotal after discount", formatter));
                item.setShippingFeeAfterDiscount(readDecimal(row, colMap, "shipping fee after discount", formatter));
                item.setPaymentPlatformDiscount(readDecimal(row, colMap, "payment platform discount", formatter));
                item.setOrderAmount(readDecimal(row, colMap, "order amount", formatter));
                item.setOrderRefundAmount(readDecimal(row, colMap, "order refund amount", formatter));
                item.setCreatedAt(parseInstant(readString(row, colMap, "created time", formatter)));
                item.setDeliveredAt(parseInstant(readString(row, colMap, "delivered time", formatter)));
                item.setCancelledAt(parseInstant(readString(row, colMap, "cancelled time", formatter)));
                item.setShippingProvider(readString(row, colMap, "shipping provider name", formatter));
                item.setTrackingId(readString(row, colMap, "tracking id", formatter));
                item.setPaymentMethod(readString(row, colMap, "payment method", formatter));
                item.setOrderChannel(readString(row, colMap, "order channel", formatter));
                item.setCreatorHandle(readString(row, colMap, "creator handle", formatter));

                results.add(item);
            }
            return results;
        } catch (PnException e) {
            throw e;
        } catch (Exception e) {
            throw new PnException(
                    ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED,
                    "Không thể đọc file Đơn hàng TikTok: " + e.getMessage()
            );
        }
    }

    public ParsedIncomeWorkbook parseIncomeWorkbook(InputStream inputStream) {
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            DataFormatter formatter = new DataFormatter();
            ParsedIncomeWorkbook result = new ParsedIncomeWorkbook();

            Sheet detailSheet = workbook.getSheet("Chi tiết đơn hàng");
            if (detailSheet == null && workbook.getNumberOfSheets() > 0) {
                detailSheet = workbook.getSheetAt(0);
            }
            if (detailSheet == null) {
                throw new PnException(ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED);
            }

            Row headerRow = detailSheet.getRow(0);
            if (headerRow == null) {
                throw new PnException(ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED);
            }

            Map<String, Integer> colMap = buildHeaderMap(headerRow, formatter);
            String idKey = resolveHeaderKey(colMap, "id đơn hàng/điều chỉnh", "order/adjustment id");
            if (idKey == null) {
                throw new PnException(
                        ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED,
                        "File Thu nhập không đúng mẫu TikTok (thiếu cột 'ID đơn hàng/điều chỉnh')."
                );
            }

            int lastRow = detailSheet.getLastRowNum();
            for (int r = 1; r <= lastRow; r++) {
                Row row = detailSheet.getRow(r);
                if (row == null) {
                    continue;
                }
                String orderId = readString(row, colMap, idKey, formatter);
                if (StringHelper.isBlank(orderId) || !isNumericOrderId(orderId)) {
                    continue;
                }

                ParsedIncomeRow inc = new ParsedIncomeRow();
                inc.setSourceRowNo(r + 1);
                inc.setOrderId(orderId);
                inc.setTransactionType(readStringByAliases(row, colMap, formatter, "loại giao dịch", "type"));
                inc.setOrderCreatedDate(parseLocalDate(readStringByAliases(row, colMap, formatter, "thời gian tạo đơn hàng", "order created time")));
                inc.setSettledDate(parseLocalDate(readStringByAliases(row, colMap, formatter, "thời gian quyết toán đơn hàng", "order settled time")));
                inc.setSettlementAmount(readDecimalByAliases(row, colMap, formatter, "tổng số tiền quyết toán", "total settlement amount"));
                inc.setTotalRevenue(readDecimalByAliases(row, colMap, formatter, "tổng doanh thu", "total revenue"));
                inc.setSubtotalAfterSellerDiscount(readDecimalByAliases(row, colMap, formatter, "tổng phụ sau giảm giá của người bán", "subtotal after seller discounts"));
                inc.setSubtotalBeforeDiscount(readDecimalByAliases(row, colMap, formatter, "tổng phụ trước giảm giá", "subtotal before discounts"));
                inc.setSellerDiscount(readDecimalByAliases(row, colMap, formatter, "giảm giá của người bán", "seller discounts"));
                inc.setRefundAfterSellerDiscount(readDecimalByAliases(row, colMap, formatter, "tổng phụ của khoản hoàn tiền sau giảm giá của người bán", "refund subtotal after seller discounts"));
                inc.setTotalFees(readDecimalByAliases(row, colMap, formatter, "tổng phí", "total fees"));
                inc.setBuyerPaid(readDecimalByAliases(row, colMap, formatter, "khách thanh toán", "customer payment"));
                inc.setPlatformDiscount(readDecimalByAliases(row, colMap, formatter, "giảm giá của nền tảng", "platform discounts"));

                Map<String, BigDecimal> feeBreakdown = new LinkedHashMap<>();
                putNonZeroFee(feeBreakdown, "transactionFee", readDecimalByAliases(row, colMap, formatter, "phí giao dịch"));
                putNonZeroFee(feeBreakdown, "commissionFee", readDecimalByAliases(row, colMap, formatter, "phí hoa hồng của tiktok shop"));
                putNonZeroFee(feeBreakdown, "sellerShippingFee", readDecimalByAliases(row, colMap, formatter, "phí vận chuyển của người bán"));
                putNonZeroFee(feeBreakdown, "affiliateCommission", readDecimalByAliases(row, colMap, formatter, "hoa hồng liên kết"));
                putNonZeroFee(feeBreakdown, "orderProcessingFee", readDecimalByAliases(row, colMap, formatter, "phí xử lý đơn hàng"));
                putNonZeroFee(feeBreakdown, "nsoFee", readDecimalByAliases(row, colMap, formatter, "phí tối ưu hóa doanh số thuần (nso)"));
                inc.setFeeBreakdown(feeBreakdown);

                result.getIncomeRows().add(inc);
            }

            // Đọc thêm sheet Lịch sử rút tiền (nếu có)
            Sheet withdrawalSheet = workbook.getSheet("Lịch sử rút tiền");
            if (withdrawalSheet != null && withdrawalSheet.getRow(0) != null) {
                Map<String, Integer> wMap = buildHeaderMap(withdrawalSheet.getRow(0), formatter);
                int wLast = withdrawalSheet.getLastRowNum();
                for (int r = 1; r <= wLast; r++) {
                    Row row = withdrawalSheet.getRow(r);
                    if (row == null) {
                        continue;
                    }
                    String refId = readStringByAliases(row, wMap, formatter, "id tham chiếu", "reference id");
                    if (StringHelper.isBlank(refId)) {
                        continue;
                    }
                    ParsedWithdrawalRow wr = new ParsedWithdrawalRow();
                    wr.setTxType(readStringByAliases(row, wMap, formatter, "loại giao dịch", "type"));
                    wr.setReferenceId(refId);
                    wr.setRequestedAt(parseLocalDate(readStringByAliases(row, wMap, formatter, "thời gian yêu cầu", "request time")));
                    wr.setSucceededAt(parseLocalDate(readStringByAliases(row, wMap, formatter, "thời gian thành công", "success time")));
                    wr.setAmount(readDecimalByAliases(row, wMap, formatter, "số tiền", "amount"));
                    wr.setTxStatus(readStringByAliases(row, wMap, formatter, "trạng thái", "status"));
                    wr.setBankAccountMasked(readStringByAliases(row, wMap, formatter, "tài khoản ngân hàng", "bank account"));
                    result.getWithdrawalRows().add(wr);
                }
            }

            return result;
        } catch (PnException e) {
            throw e;
        } catch (Exception e) {
            throw new PnException(
                    ErrorCodes.VALIDATION.EXCEL_PARSE_FAILED,
                    "Không thể đọc file Thu nhập TikTok: " + e.getMessage()
            );
        }
    }

    private void putNonZeroFee(Map<String, BigDecimal> map, String key, BigDecimal val) {
        if (val != null && val.compareTo(BigDecimal.ZERO) != 0) {
            map.put(key, val);
        }
    }

    private Map<String, Integer> buildHeaderMap(Row headerRow, DataFormatter formatter) {
        Map<String, Integer> map = new HashMap<>();
        short lastCell = headerRow.getLastCellNum();
        for (int c = 0; c < lastCell; c++) {
            Cell cell = headerRow.getCell(c);
            if (cell == null) {
                continue;
            }
            String raw = formatter.formatCellValue(cell);
            String normalized = StringHelper.toLowerCase(StringHelper.trim(raw));
            if (StringHelper.isNotBlank(normalized) && !map.containsKey(normalized)) {
                map.put(normalized, c);
            }
        }
        return map;
    }

    private String resolveHeaderKey(Map<String, Integer> map, String... aliases) {
        for (String alias : aliases) {
            String key = StringHelper.toLowerCase(alias);
            if (map.containsKey(key)) {
                return key;
            }
        }
        return null;
    }

    private String readStringByAliases(Row row, Map<String, Integer> map, DataFormatter formatter, String... aliases) {
        String key = resolveHeaderKey(map, aliases);
        if (key == null) {
            return "";
        }
        return readString(row, map, key, formatter);
    }

    private BigDecimal readDecimalByAliases(Row row, Map<String, Integer> map, DataFormatter formatter, String... aliases) {
        String key = resolveHeaderKey(map, aliases);
        if (key == null) {
            return BigDecimal.ZERO;
        }
        return readDecimal(row, map, key, formatter);
    }

    private String readString(Row row, Map<String, Integer> map, String key, DataFormatter formatter) {
        Integer idx = map.get(key);
        if (idx == null) {
            return "";
        }
        Cell cell = row.getCell(idx);
        if (cell == null) {
            return "";
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            LocalDateTime ldt = cell.getLocalDateTimeCellValue();
            return ldt.format(DT_DMY_HMS);
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            BigDecimal bd = BigDecimal.valueOf(cell.getNumericCellValue());
            return bd.stripTrailingZeros().toPlainString();
        }
        return StringHelper.trim(formatter.formatCellValue(cell));
    }

    private int readInt(Row row, Map<String, Integer> map, String key, DataFormatter formatter) {
        BigDecimal dec = readDecimal(row, map, key, formatter);
        return dec.intValue();
    }

    private BigDecimal readDecimal(Row row, Map<String, Integer> map, String key, DataFormatter formatter) {
        Integer idx = map.get(key);
        if (idx == null) {
            return BigDecimal.ZERO;
        }
        Cell cell = row.getCell(idx);
        if (cell == null) {
            return BigDecimal.ZERO;
        }
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        String raw = StringHelper.trim(formatter.formatCellValue(cell));
        if (StringHelper.isBlank(raw) || "-".equals(raw) || "/".equals(raw)) {
            return BigDecimal.ZERO;
        }
        String cleaned = raw.replace(",", "").replace(" ", "");
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private boolean isNumericOrderId(String value) {
        String trimmed = StringHelper.trim(value);
        if (trimmed.length() < 6) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private Instant parseInstant(String raw) {
        if (StringHelper.isBlank(raw)) {
            return null;
        }
        String trimmed = StringHelper.trim(raw);
        try {
            LocalDateTime ldt = LocalDateTime.parse(trimmed, DT_DMY_HMS);
            return ldt.toInstant(VN_OFFSET);
        } catch (Exception ignored) {
            // Try fallback format
        }
        try {
            LocalDateTime ldt = LocalDateTime.parse(trimmed, DT_YMD_HMS);
            return ldt.toInstant(VN_OFFSET);
        } catch (Exception ignored) {
            // Try date-only fallback
        }
        LocalDate ld = parseLocalDate(trimmed);
        if (ld != null) {
            return ld.atStartOfDay().toInstant(VN_OFFSET);
        }
        return null;
    }

    private LocalDate parseLocalDate(String raw) {
        if (StringHelper.isBlank(raw)) {
            return null;
        }
        String trimmed = StringHelper.trim(raw);
        if (trimmed.length() >= 10) {
            String datePart = trimmed.substring(0, 10);
            try {
                return LocalDate.parse(datePart, D_YMD_SLASH);
            } catch (Exception ignored) {
                // Try next
            }
            try {
                return LocalDate.parse(datePart, D_DMY_SLASH);
            } catch (Exception ignored) {
                // Try next
            }
            try {
                return LocalDate.parse(datePart, D_ISO);
            } catch (Exception ignored) {
                // Unrecognized
            }
        }
        return null;
    }
}
