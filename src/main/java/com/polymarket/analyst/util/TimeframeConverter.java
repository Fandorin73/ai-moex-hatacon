package com.polymarket.analyst.util;

public class TimeframeConverter {

    private TimeframeConverter() {
    }

    public static long toEpochStart(String timeframe) {
        long nowSeconds = System.currentTimeMillis() / 1000;
        return switch (timeframe) {
            case "7d" -> nowSeconds - 7L * 24 * 3600;
            case "30d" -> nowSeconds - 30L * 24 * 3600;
            default -> 0L;
        };
    }

    public static boolean isWithinTimeframe(long tradeTimestamp, String timeframe) {
        if ("all_time".equals(timeframe)) {
            return true;
        }
        return tradeTimestamp >= toEpochStart(timeframe);
    }
}