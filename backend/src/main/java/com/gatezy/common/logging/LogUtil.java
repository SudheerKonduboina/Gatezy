package com.gatezy.common.logging;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.Map;

@Slf4j
public final class LogUtil {

    private LogUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static void withContext(Map<String, String> context, Runnable action) {
        Map<String, String> previousContext = MDC.getCopyOfContextMap();
        try {
            context.forEach(MDC::put);
            action.run();
        } finally {
            if (previousContext != null) {
                MDC.setContextMap(previousContext);
            } else {
                MDC.clear();
            }
        }
    }

    public static void logWithUserId(String userId, String message, Object... args) {
        MDC.put("userId", userId);
        try {
            log.info(message, args);
        } finally {
            MDC.remove("userId");
        }
    }

    public static void logAuthEvent(String userId, String event, String details) {
        MDC.put("userId", userId);
        MDC.put("authEvent", event);
        try {
            log.info("Auth event [{}]: {}", event, details);
        } finally {
            MDC.remove("userId");
            MDC.remove("authEvent");
        }
    }
}
