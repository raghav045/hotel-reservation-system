package com.hrs.common.correlation;

public class CorrelationContext {
    private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<>();
    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";

    public static void setCorrelationId(String correlationId) {
        CORRELATION_ID.set(correlationId);
    }

    public static String getCorrelationId() {
        String id = CORRELATION_ID.get();
        return id != null ? id : "NO-CORRELATION-ID";
    }

    public static void clear() {
        CORRELATION_ID.remove();
    }
}
