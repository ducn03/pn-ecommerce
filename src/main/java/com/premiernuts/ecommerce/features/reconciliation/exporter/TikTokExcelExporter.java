package com.premiernuts.ecommerce.features.reconciliation.exporter;

import com.premiernuts.ecommerce.core.exception.ErrorCodes;
import com.premiernuts.ecommerce.core.exception.PnException;
import com.premiernuts.ecommerce.features.reconciliation.dto.InvoiceRowDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationResponseDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationRowDTO;
import com.premiernuts.ecommerce.features.reconciliation.dto.ReconciliationSummaryDTO;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class TikTokExcelExporter {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] exportWorkbook(ReconciliationResponseDTO reconciliation, List<InvoiceRowDTO> invoices) {
        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            DataFormat dataFormat = wb.createDataFormat();
            short moneyFmt = dataFormat.getFormat("#,##0");
            short decimalFmt = dataFormat.getFormat("#,##0.00");

            XSSFCellStyle titleStyle = createTitleStyle(wb);
            XSSFCellStyle subtitleStyle = createSubtitleStyle(wb);
            XSSFCellStyle headerStyle = createHeaderStyle(wb);
            XSSFCellStyle textStyle = createTextStyle(wb);
            XSSFCellStyle moneyStyle = createMoneyStyle(wb, moneyFmt, false);
            XSSFCellStyle decimalStyle = createMoneyStyle(wb, decimalFmt, false);
            XSSFCellStyle totalLabelStyle = createTotalStyle(wb, moneyFmt, false);
            XSSFCellStyle totalMoneyStyle = createTotalStyle(wb, moneyFmt, true);
            XSSFCellStyle warnCellStyle = createWarnCellStyle(wb);

            buildReconciliationSheet(wb, reconciliation, titleStyle, subtitleStyle, headerStyle, textStyle, moneyStyle, totalLabelStyle, totalMoneyStyle);
            buildInvoiceSheet(wb, invoices, titleStyle, subtitleStyle, headerStyle, textStyle, moneyStyle, decimalStyle, totalLabelStyle, totalMoneyStyle, warnCellStyle);

            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new PnException(ErrorCodes.SYSTEM.INTERNAL_ERROR, "Lỗi xuất file Excel TikTok: " + e.getMessage());
        }
    }

    private void buildReconciliationSheet(
            XSSFWorkbook wb,
            ReconciliationResponseDTO data,
            XSSFCellStyle titleStyle,
            XSSFCellStyle subtitleStyle,
            XSSFCellStyle headerStyle,
            XSSFCellStyle textStyle,
            XSSFCellStyle moneyStyle,
            XSSFCellStyle totalLabelStyle,
            XSSFCellStyle totalMoneyStyle
    ) {
        Sheet sheet = wb.createSheet("Doi chieu");
        ReconciliationSummaryDTO s = data.getSummary();

        Row r1 = sheet.createRow(1);
        Cell cTitle = r1.createCell(0);
        cTitle.setCellValue("THÔNG TIN ĐỐI CHIẾU & LẬP HÓA ĐƠN TIKTOK SHOP");
        cTitle.setCellStyle(titleStyle);

        Row r2 = sheet.createRow(2);
        Cell cSub = r2.createCell(0);
        cSub.setCellValue(
                s.getTotalOrders() + " đơn • " + s.getDeliveredOrders() + " đã giao (gồm "
                        + s.getSettledOrders() + " đã quyết toán và " + s.getPendingIncomeOrders()
                        + " chưa có trong income) • " + s.getCancelledOrders() + " đã hủy • VND"
        );
        cSub.setCellStyle(subtitleStyle);

        String[] headers = {
                "STT", "Mã đơn đầy đủ", "Ngày giao thực tế", "Tên hàng hóa", "SL", "ĐVT",
                "Giá gốc", "Giảm giá người bán", "Voucher nền tảng", "Giảm giá thanh toán",
                "Giá sau chiết khấu", "Khách thanh toán (gồm VAT)", "Phí sàn ròng",
                "Tiền quyết toán", "Lệch giá / voucher", "Lệch quyết toán",
                "Trạng thái nguồn", "Dòng nguồn"
        };

        Row headerRow = sheet.createRow(5);
        headerRow.setHeightInPoints(26);
        for (int i = 0; i < headers.length; i++) {
            Cell c = headerRow.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(headerStyle);
        }

        int rowIdx = 6;
        for (ReconciliationRowDTO item : data.getRows()) {
            Row row = sheet.createRow(rowIdx++);
            setCellText(row, 0, String.valueOf(item.getRowNo()), textStyle);
            setCellText(row, 1, item.getOrderId(), textStyle);
            setCellText(row, 2, formatDate(item.getDeliveredDate()), textStyle);
            setCellText(row, 3, item.getProductName(), textStyle);
            setCellMoney(row, 4, BigDecimal.valueOf(item.getQuantity()), moneyStyle);
            setCellText(row, 5, item.getUnit(), textStyle);
            setCellMoney(row, 6, item.getOriginalPrice(), moneyStyle);
            setCellMoney(row, 7, item.getSellerDiscount(), moneyStyle);
            setCellMoney(row, 8, item.getPlatformVoucher(), moneyStyle);
            setCellMoney(row, 9, item.getPaymentDiscount(), moneyStyle);
            setCellMoney(row, 10, item.getAfterDiscountPrice(), moneyStyle);
            setCellMoney(row, 11, item.getBuyerPaid(), moneyStyle);
            setCellMoney(row, 12, item.getNetPlatformFee(), moneyStyle);
            setCellMoney(row, 13, item.getSettlementAmount(), moneyStyle);
            setCellMoney(row, 14, item.getPriceDiff(), moneyStyle);
            setCellMoney(row, 15, item.getSettlementDiff(), moneyStyle);
            setCellText(row, 16, item.getSourceStatusLabel(), textStyle);
            setCellText(row, 17, item.getSourceTraceLabel(), textStyle);
        }

        Row totalRow = sheet.createRow(rowIdx + 1);
        setCellText(totalRow, 0, "TỔNG (chỉ đơn đã giao)", totalLabelStyle);
        setCellMoney(totalRow, 4, BigDecimal.valueOf(s.getDeliveredQuantity()), totalMoneyStyle);
        setCellMoney(totalRow, 6, s.getOriginalPriceTotal(), totalMoneyStyle);
        setCellMoney(totalRow, 7, s.getSellerDiscountTotal(), totalMoneyStyle);
        setCellMoney(totalRow, 8, s.getPlatformVoucherTotal(), totalMoneyStyle);
        setCellMoney(totalRow, 9, s.getPaymentDiscountTotal(), totalMoneyStyle);
        setCellMoney(totalRow, 10, s.getAfterDiscountTotal(), totalMoneyStyle);
        setCellMoney(totalRow, 11, s.getBuyerPaidTotal(), totalMoneyStyle);
        setCellMoney(totalRow, 12, s.getNetPlatformFeeTotal(), totalMoneyStyle);
        setCellMoney(totalRow, 13, s.getSettlementAmountTotal(), totalMoneyStyle);

        int[] widths = {6, 22, 15, 32, 7, 8, 13, 15, 15, 14, 15, 18, 14, 15, 14, 14, 24, 24};
        for (int i = 0; i < widths.length; i++) {
            sheet.setColumnWidth(i, widths[i] * 256);
        }
    }

    private void buildInvoiceSheet(
            XSSFWorkbook wb,
            List<InvoiceRowDTO> invoices,
            XSSFCellStyle titleStyle,
            XSSFCellStyle subtitleStyle,
            XSSFCellStyle headerStyle,
            XSSFCellStyle textStyle,
            XSSFCellStyle moneyStyle,
            XSSFCellStyle decimalStyle,
            XSSFCellStyle totalLabelStyle,
            XSSFCellStyle totalMoneyStyle,
            XSSFCellStyle warnCellStyle
    ) {
        Sheet sheet = wb.createSheet("Lap hoa don");

        Row r1 = sheet.createRow(1);
        Cell cTitle = r1.createCell(0);
        cTitle.setCellValue("THÔNG TIN LẬP HÓA ĐƠN TIKTOK SHOP");
        cTitle.setCellStyle(titleStyle);

        Row r2 = sheet.createRow(2);
        Cell cSub = r2.createCell(0);
        cSub.setCellValue(invoices.size() + " đơn đã giao • Đơn vị tiền: VND • Ô vàng cần kế toán xác nhận trước khi xuất HĐ");
        cSub.setCellStyle(subtitleStyle);

        String[] headers = {
                "STT", "Mã đơn đầy đủ", "Ngày giao thực tế", "Tên người mua HĐ",
                "Địa chỉ người mua HĐ", "MST / Định danh", "Tên hàng hóa", "Mã hàng",
                "ĐVT", "Số lượng", "Giá sau CK người bán – tham chiếu",
                "Cơ sở giá / thuế", "Thuế suất VAT", "Đơn giá chưa VAT",
                "Tiền chưa VAT", "Tiền VAT", "Tổng tiền HĐ dự tính",
                "Ngày lập HĐ thực tế", "Số hóa đơn", "Đã kiểm tra người mua", "Việc còn cần làm"
        };

        Row headerRow = sheet.createRow(5);
        headerRow.setHeightInPoints(26);
        for (int i = 0; i < headers.length; i++) {
            Cell c = headerRow.createCell(i);
            c.setCellValue(headers[i]);
            c.setCellStyle(headerStyle);
        }

        int rowIdx = 6;
        BigDecimal totalRef = BigDecimal.ZERO;
        BigDecimal totalBeforeVat = BigDecimal.ZERO;
        BigDecimal totalVat = BigDecimal.ZERO;
        BigDecimal totalInvoice = BigDecimal.ZERO;

        for (InvoiceRowDTO inv : invoices) {
            Row row = sheet.createRow(rowIdx++);
            setCellText(row, 0, String.valueOf(inv.getRowNo()), textStyle);
            setCellText(row, 1, inv.getOrderId(), textStyle);
            setCellText(row, 2, formatDate(inv.getDeliveredDate()), textStyle);
            setCellTextOrWarn(row, 3, inv.getBuyerInvoiceName(), textStyle, warnCellStyle);
            setCellTextOrWarn(row, 4, inv.getBuyerInvoiceAddress(), textStyle, warnCellStyle);
            setCellText(row, 5, inv.getBuyerTaxCode(), textStyle);
            setCellText(row, 6, inv.getProductName(), textStyle);
            setCellText(row, 7, inv.getCanonicalCode(), textStyle);
            setCellText(row, 8, inv.getUnit(), textStyle);
            setCellMoney(row, 9, BigDecimal.valueOf(inv.getQuantity()), moneyStyle);
            setCellMoney(row, 10, inv.getReferencePriceAfterSellerDiscount(), moneyStyle);
            setCellTextOrWarn(row, 11, formatTaxBasisLabel(inv.getTaxBasis()), textStyle, warnCellStyle);
            setCellTextOrWarn(row, 12, formatVatRate(inv.getVatRate()), textStyle, warnCellStyle);
            setCellMoney(row, 13, inv.getUnitPriceBeforeVat(), decimalStyle);
            setCellMoney(row, 14, inv.getAmountBeforeVat(), moneyStyle);
            setCellMoney(row, 15, inv.getVatAmount(), moneyStyle);
            setCellMoney(row, 16, inv.getInvoiceTotalAmount(), moneyStyle);
            setCellTextOrWarn(row, 17, formatDate(inv.getInvoiceDate()), textStyle, warnCellStyle);
            setCellTextOrWarn(row, 18, inv.getInvoiceNumber(), textStyle, warnCellStyle);
            String verifiedText = "";
            if (Boolean.TRUE.equals(inv.getBuyerVerified())) {
                verifiedText = "Đã kiểm tra";
            }
            setCellTextOrWarn(row, 19, verifiedText, textStyle, warnCellStyle);
            setCellText(row, 20, inv.getPendingAction(), textStyle);

            if (inv.getReferencePriceAfterSellerDiscount() != null) {
                totalRef = totalRef.add(inv.getReferencePriceAfterSellerDiscount());
            }
            if (inv.getAmountBeforeVat() != null) {
                totalBeforeVat = totalBeforeVat.add(inv.getAmountBeforeVat());
            }
            if (inv.getVatAmount() != null) {
                totalVat = totalVat.add(inv.getVatAmount());
            }
            if (inv.getInvoiceTotalAmount() != null) {
                totalInvoice = totalInvoice.add(inv.getInvoiceTotalAmount());
            }
        }

        Row totalRow = sheet.createRow(rowIdx + 1);
        setCellText(totalRow, 0, "TỔNG CỘNG", totalLabelStyle);
        setCellMoney(totalRow, 10, totalRef, totalMoneyStyle);
        setCellMoney(totalRow, 14, totalBeforeVat, totalMoneyStyle);
        setCellMoney(totalRow, 15, totalVat, totalMoneyStyle);
        setCellMoney(totalRow, 16, totalInvoice, totalMoneyStyle);

        int[] widths = {6, 22, 15, 22, 26, 16, 30, 12, 8, 9, 18, 16, 12, 15, 15, 13, 16, 15, 16, 16, 28};
        for (int i = 0; i < widths.length; i++) {
            sheet.setColumnWidth(i, widths[i] * 256);
        }
    }

    private void setCellText(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        if (value != null) {
            cell.setCellValue(value);
        }
        cell.setCellStyle(style);
    }

    private void setCellTextOrWarn(Row row, int col, String value, CellStyle normal, CellStyle warn) {
        Cell cell = row.createCell(col);
        if (value != null && !value.isEmpty()) {
            cell.setCellValue(value);
            cell.setCellStyle(normal);
        } else {
            cell.setCellStyle(warn);
        }
    }

    private void setCellMoney(Row row, int col, BigDecimal value, CellStyle style) {
        Cell cell = row.createCell(col);
        if (value != null) {
            cell.setCellValue(value.doubleValue());
        }
        cell.setCellStyle(style);
    }

    private String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(DATE_FMT);
    }

    private String formatTaxBasisLabel(String basis) {
        if ("VAT_INCLUDED".equals(basis)) {
            return "Đã gồm VAT";
        }
        if ("VAT_EXCLUDED".equals(basis)) {
            return "Chưa gồm VAT";
        }
        if ("NO_VAT".equals(basis)) {
            return "Không tính VAT";
        }
        return "";
    }

    private String formatVatRate(BigDecimal rate) {
        if (rate == null) {
            return "";
        }
        BigDecimal pct = rate.multiply(BigDecimal.valueOf(100)).stripTrailingZeros();
        return pct.toPlainString() + "%";
    }

    private XSSFCellStyle createTitleStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        return style;
    }

    private XSSFCellStyle createSubtitleStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setItalic(true);
        font.setFontHeightInPoints((short) 10);
        style.setFont(font);
        return style;
    }

    private XSSFCellStyle createHeaderStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 0x24, (byte) 0x3C, (byte) 0x56}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor((short) 9); // White
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);
        applyThinBorder(style);
        return style;
    }

    private XSSFCellStyle createTextStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorder(style);
        return style;
    }

    private XSSFCellStyle createWarnCellStyle(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 0xFF, (byte) 0xF9, (byte) 0xDB}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorder(style);
        return style;
    }

    private XSSFCellStyle createMoneyStyle(XSSFWorkbook wb, short fmt, boolean bold) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setDataFormat(fmt);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        if (bold) {
            Font font = wb.createFont();
            font.setBold(true);
            style.setFont(font);
        }
        applyThinBorder(style);
        return style;
    }

    private XSSFCellStyle createTotalStyle(XSSFWorkbook wb, short fmt, boolean numeric) {
        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 0xE8, (byte) 0xEF, (byte) 0xF5}, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        if (numeric) {
            style.setDataFormat(fmt);
            style.setAlignment(HorizontalAlignment.RIGHT);
        }
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorder(style);
        return style;
    }

    private void applyThinBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}
