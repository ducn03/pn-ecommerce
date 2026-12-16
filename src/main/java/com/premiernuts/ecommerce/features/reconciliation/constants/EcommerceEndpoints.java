package com.premiernuts.ecommerce.features.reconciliation.constants;

import com.premiernuts.ecommerce.core.constants.ApiConstants;

public final class EcommerceEndpoints {

    private EcommerceEndpoints() {
    }

    public static final String BASE = ApiConstants.API_V1 + "/ecommerce";
    public static final String IMPORT_TIKTOK = "/imports/tiktok";
    public static final String IMPORTS = "/imports";
    public static final String RECONCILIATION = "/reconciliation";
    public static final String INVOICES = "/invoices";
    public static final String INVOICE_BY_ID = "/invoices/{id}";
    public static final String INVOICE_BULK_TAX = "/invoices/bulk-tax";
    public static final String EXPORT_TIKTOK = "/export/tiktok";
    public static final String SKU_MAPPINGS = "/sku-mappings";
    public static final String SKU_MAPPING_BY_ID = "/sku-mappings/{id}";
    public static final String WITHDRAWALS = "/withdrawals";
}
