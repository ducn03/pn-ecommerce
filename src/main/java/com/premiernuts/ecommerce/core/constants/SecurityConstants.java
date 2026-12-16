package com.premiernuts.ecommerce.core.constants;

public final class SecurityConstants {

    private SecurityConstants() {
    }

    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";

    public static final String CLAIM_USER_ID = "userId";
    public static final String CLAIM_COMPANY_ID = "companyId";
    public static final String CLAIM_ROLES = "roles";
    public static final String CLAIM_PERMISSIONS = "permissions";
    public static final String WILDCARD_PERMISSION = "*";

    public static final String REQ_ATTR_USER_PRINCIPAL = "USER_PRINCIPAL";
    public static final String REQ_ATTR_USER_ID = "USER_ID";
}
