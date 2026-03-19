package com.polymarket.analyst.service;

import com.polymarket.analyst.model.internal.BotDetectionResult;
import com.polymarket.analyst.model.polymarket.TradeRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BotDetectionService {

    @Value("${app.bot-detection.score-threshold:0.6}")
    private double scoreThreshold;

    @Value("${app.bot-detection.min-trades-for-analysis:5}")
    private int minTradesForAnalysis;

    public BotDetectionResult detect(List<TradeRecord> trades) {
        List<String> reasons = new ArrayList<>();

        if (trades == null || trades.size() < minTradesForAnalysis) {
            return BotDetectionResult.builder()
                    .isBot(false)
                    .confidence(0.0)
                    .reasons(List.of("Insufficient trade data"))
                    .build();
        }

        double score = 0.0;

        double tradesPerDay = computeTradesPerDay(trades);
        if (tradesPerDay > 20) {
            score += 0.35;
            reasons.add(String.format("High trade frequency: %.1f trades/day", tradesPerDay));
        } else if (tradesPerDay > 10) {
            score += 0.15;
            reasons.add(String.format("Elevated trade frequency: %.1f trades/day", tradesPerDay));
        }

        double priceStdDev = computeStdDev(trades.stream()
                .filter(t -> t.getPrice() != null)
                .mapToDouble(TradeRecord::getPrice)
                .toArray());
        if (priceStdDev < 0.02 && priceStdDev > 0) {
            score += 0.25;
            reasons.add(String.format("Very uniform prices (stddev=%.4f)", priceStdDev));
        }

        double sizeStdDev = computeStdDev(trades.stream()
                .filter(t -> t.getSize() != null)
                .mapToDouble(TradeRecord::getSize)
                .toArray());
        double meanSize = trades.stream()
                .filter(t -> t.getSize() != null)
                .mapToDouble(TradeRecord::getSize)
                .average().orElse(1.0);
        double sizeCoV = meanSize > 0 ? sizeStdDev / meanSize : 1.0;
        if (sizeCoV < 0.05) {
            score += 0.25;
            reasons.add(String.format("Highly consistent trade sizes (CoV=%.3f)", sizeCoV));
        }

        double intervalStdDev = computeIntervalStdDev(trades);
        if (intervalStdDev < 60 && intervalStdDev > 0) {
            score += 0.15;
            reasons.add(String.format("Very regular trade intervals (stddev=%.1fs)", intervalStdDev));
        }

        return BotDetectionResult.builder()
                .isBot(score >= scoreThreshold)
                .confidence(Math.min(score, 1.0))
                .reasons(reasons)
                .build();
    }

    private double computeTradesPerDay(List<TradeRecord> trades) {
        if (trades.size() < 2) return 0;
        long min = trades.stream().filter(t -> t.getTimestamp() != null)
                .mapToLong(TradeRecord::getTimestamp).min().orElse(0);
        long max = trades.stream().filter(t -> t.getTimestamp() != null)
                .mapToLong(TradeRecord::getTimestamp).max().orElse(0);
        double days = (max - min) / 86400.0;
        return days > 0 ? trades.size() / days : trades.size();
    }

    private double computeIntervalStdDev(List<TradeRecord> trades) {
        List<Long> sorted = trades.stream()
                .filter(t -> t.getTimestamp() != null)
                .map(TradeRecord::getTimestamp)
                .sorted()
                .toList();
        if (sorted.size() < 2) return Double.MAX_VALUE;
        double[] intervals = new double[sorted.size() - 1];
        for (int i = 0; i < intervals.length; i++) {
            intervals[i] = sorted.get(i + 1) - sorted.get(i);
        }
        return computeStdDev(intervals);
    }

    private double computeStdDev(double[] values) {
        if (values.length < 2) return Double.MAX_VALUE;
        double mean = 0;
        for (double v : values) mean += v;
        mean /= values.length;
        double variance = 0;
        for (double v : values) variance += (v - mean) * (v - mean);
        return Math.sqrt(variance / values.length);
    }
}