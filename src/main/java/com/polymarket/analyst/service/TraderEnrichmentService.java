package com.polymarket.analyst.service;

import com.polymarket.analyst.client.DataApiClient;
import com.polymarket.analyst.model.internal.TraderProfile;
import com.polymarket.analyst.model.polymarket.PositionRecord;
import com.polymarket.analyst.model.polymarket.TradeRecord;
import com.polymarket.analyst.util.TimeframeConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraderEnrichmentService {

    private final DataApiClient dataApiClient;

    public double computeTotalPnl(String address, String timeframe) {
        List<PositionRecord> open = dataApiClient.getPositions(address, 100);
        List<PositionRecord> closed = dataApiClient.getClosedPositions(address, 100);

        double openPnl = open.stream()
                .filter(p -> p.getCashPnl() != null)
                .mapToDouble(PositionRecord::getCashPnl)
                .sum();

        double closedPnl = closed.stream()
                .filter(p -> p.getRealizedPnl() != null)
                .mapToDouble(PositionRecord::getRealizedPnl)
                .sum();

        return openPnl + closedPnl;
    }

    public TraderProfile buildProfile(String address, String timeframe) {
        List<TradeRecord> trades = dataApiClient.getTrades(address, 200);

        List<TradeRecord> filtered = "all_time".equals(timeframe)
                ? trades
                : trades.stream()
                .filter(t -> t.getTimestamp() != null
                        && TimeframeConverter.isWithinTimeframe(t.getTimestamp(), timeframe))
                .collect(Collectors.toList());

        List<PositionRecord> open = dataApiClient.getPositions(address, 50);
        List<PositionRecord> closed = dataApiClient.getClosedPositions(address, 100);

        double totalPnl = open.stream().filter(p -> p.getCashPnl() != null)
                .mapToDouble(PositionRecord::getCashPnl).sum()
                + closed.stream().filter(p -> p.getRealizedPnl() != null)
                .mapToDouble(PositionRecord::getRealizedPnl).sum();

        long winCount = closed.stream()
                .filter(p -> p.getRealizedPnl() != null && p.getRealizedPnl() > 0)
                .count();
        double winRate = closed.isEmpty() ? 0 : (double) winCount / closed.size() * 100;

        double tradesPerDay = computeTradesPerDay(filtered);

        List<String> categories = Stream.concat(open.stream().map(PositionRecord::getTitle),
                        closed.stream().map(PositionRecord::getTitle))
                .filter(t -> t != null && !t.isBlank())
                .distinct()
                .limit(5)
                .collect(Collectors.toList());

        return TraderProfile.builder()
                .address(address)
                .totalPnl(totalPnl)
                .tradeCount(filtered.size())
                .tradesPerDay(tradesPerDay)
                .winRate(winRate)
                .marketCategories(categories)
                .build();
    }

    private double computeTradesPerDay(List<TradeRecord> trades) {
        if (trades.size() < 2) return trades.size();
        long min = trades.stream().filter(t -> t.getTimestamp() != null)
                .mapToLong(TradeRecord::getTimestamp).min().orElse(0);
        long max = trades.stream().filter(t -> t.getTimestamp() != null)
                .mapToLong(TradeRecord::getTimestamp).max().orElse(0);
        double days = (max - min) / 86400.0;
        return days > 0 ? trades.size() / days : trades.size();
    }
}