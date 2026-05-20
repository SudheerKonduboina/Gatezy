package com.gatezy.common.constants;

public final class ApiConstants {

    public static final String API_V1 = "/api/v1";
    public static final String AUTH_BASE = API_V1 + "/auth";
    public static final String ADMIN_BASE = API_V1 + "/admin";
    public static final String VENDOR_BASE = API_V1 + "/vendor";
    public static final String PARTNER_BASE = API_V1 + "/partner";
    public static final String HEALTH_ENDPOINT = API_V1 + "/health";

    private ApiConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
