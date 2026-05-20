package com.gatezy.common.constants;

public final class RedisConstants {

    public static final String REFRESH_TOKEN_PREFIX = "session:refresh:";
    public static final String MENU_CACHE_PREFIX = "cache:menu:";
    public static final String ORDER_CACHE_PREFIX = "cache:order:";
    public static final String ACTIVE_RIDERS_KEY = "geo:riders:active";
    public static final String RATE_LIMIT_PREFIX = "ratelimit:";

    private RedisConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
}
