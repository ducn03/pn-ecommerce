package com.premiernuts.ecommerce.core.exception;

public final class ErrorCodes {

    private ErrorCodes() {
    }

    public static final class VALIDATION {
        private VALIDATION() {
        }

        public static final String INVALID_INPUT = "40000001";
        public static final String MISSING_EXCEL_FILE = "40001001";
        public static final String INVALID_FILE_FORMAT = "40001002";
        public static final String EXCEL_PARSE_FAILED = "40001003";
        public static final String INVALID_SKU_MAPPING = "40001004";
        public static final String INVALID_TAX_CONFIG = "40001005";
        public static final String EMPTY_ORDER_LIST = "40001006";
    }

    public static final class UNAUTHORIZED {
        private UNAUTHORIZED() {
        }

        public static final String UNAUTHORIZED = "40100001";
        public static final String TOKEN_EXPIRED = "40100002";
        public static final String TOKEN_INVALID = "40100003";
    }

    public static final class FORBIDDEN {
        private FORBIDDEN() {
        }

        public static final String ACCESS_DENIED = "40300001";
    }

    public static final class NOT_FOUND {
        private NOT_FOUND() {
        }

        public static final String ORDER_NOT_FOUND = "40400001";
        public static final String SKU_MAPPING_NOT_FOUND = "40400002";
    }

    public static final class SYSTEM {
        private SYSTEM() {
        }

        public static final String INTERNAL_ERROR = "50000001";
    }
}
