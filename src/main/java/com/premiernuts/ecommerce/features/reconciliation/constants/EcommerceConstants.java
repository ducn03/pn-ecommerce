package com.premiernuts.ecommerce.features.reconciliation.constants;

public final class EcommerceConstants {

    private EcommerceConstants() {
    }

    public static final String XLSX_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    public static final String EXPORT_TIKTOK_FILENAME = "PremierNuts_TikTok_DoiChieu_HoaDon.xlsx";
    public static final String DEFAULT_ORDER_FILENAME = "OrderSKUList.xlsx";
    public static final String DEFAULT_INCOME_FILENAME = "Income.xlsx";
    public static final String EMPTY_JSON = "{}";
    public static final String DATE_PATTERN_VN = "dd/MM/yyyy";

    public static final String SORT_DELIVERED_AT = "deliveredAt";
    public static final String SORT_ORDER_CREATED_AT = "orderCreatedAt";
    public static final String SORT_ID = "id";

    public static final String KW_CANCEL_VI = "hủy";
    public static final String KW_CANCEL_EN = "cancel";
    public static final String KW_COMPLETED_VI = "hoàn tất";
    public static final String KW_COMPLETED_EN = "completed";
    public static final String KW_DELIVERED_VI = "đã giao";
    public static final String KW_DELIVERED_EN = "delivered";

    public static final String MSG_DEFAULT_UNIT = "ecommerce.default.unit";
    public static final String MSG_IMPORT_SUCCESS = "ecommerce.import.success";
    public static final String MSG_IMPORT_ORDER_SUMMARY = "ecommerce.import.orderSummary";
    public static final String MSG_IMPORT_INCOME_SUMMARY = "ecommerce.import.incomeSummary";
    public static final String MSG_MISSING_ORDER_ITEMS = "ecommerce.reconciliation.missingItems";

    public static final String MSG_INVOICE_PENDING_TAX = "ecommerce.invoice.pending.tax";
    public static final String MSG_INVOICE_PENDING_BUYER = "ecommerce.invoice.pending.buyer";
    public static final String MSG_INVOICE_PENDING_DATE = "ecommerce.invoice.pending.date";
    public static final String MSG_INVOICE_PENDING_NUMBER = "ecommerce.invoice.pending.number";
    public static final String MSG_INVOICE_DONE = "ecommerce.invoice.pending.done";

    public static final String MSG_STATUS_FEE_AT_ROW = "ecommerce.status.feeAtRow";
    public static final String MSG_STATUS_SETTLED_MULTI = "ecommerce.status.settledMulti";
    public static final String MSG_STATUS_SETTLED = "ecommerce.status.settled";
    public static final String MSG_STATUS_DELIVERED_ZERO_NO_IN = "ecommerce.status.deliveredZeroNoIncome";
    public static final String MSG_STATUS_DELIVERED_NO_IN = "ecommerce.status.deliveredNoIncome";
    public static final String MSG_STATUS_CANCELLED_REFUNDED = "ecommerce.status.cancelledRefunded";
    public static final String MSG_STATUS_CANCELLED_NO_IN = "ecommerce.status.cancelledNoIncome";
    public static final String MSG_STATUS_IN_TRANSIT = "ecommerce.status.inTransit";

    public static final String MSG_TRACE_ORDER = "ecommerce.trace.order";
    public static final String MSG_TRACE_INCOME = "ecommerce.trace.income";
    public static final String MSG_TRACE_SHIPPING = "ecommerce.trace.shipping";
}
