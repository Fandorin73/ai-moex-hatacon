package com.polymarket.analyst.service;

import com.polymarket.analyst.client.DataApiClient;
import com.polymarket.analyst.model.polymarket.TradeRecord;
import com.polymarket.analyst.util.TimeframeConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final DataApiClient dataApiClient;
    private final TraderEnrichmentService enrichmentService;

    @Value("${app.polymarket.trade-discovery-limit:500}")
    private int tradeDiscoveryLimit;

    public Map<String, Double> getTopTradersByPnl(int limit, String timeframe) {
        log.info("Discovering active traders for timeframe={}, limit={}", timeframe, limit);

        List<TradeRecord> recentTrades = dataApiClient.getRecentGlobalTrades(tradeDiscoveryLimit);

        List<String> candidates = recentTrades.stream()
                .filter(t -> t.getProxyWallet() != null && !t.getProxyWallet().isBlank())
                .filter(t -> t.getTimestamp() != null
                        && TimeframeConverter.isWithinTimeframe(t.getTimestamp(), timeframe))
                .map(TradeRecord::getProxyWallet)
                .distinct()
                .limit((long) limit * 5)
                .collect(Collectors.toList());

        log.info("Found {} unique wallet candidates", candidates.size());

        Map<String, Double> pnlMap = new LinkedHashMap<>();
        for (String address : candidates) {
            try {
                double pnl = enrichmentService.computeTotalPnl(address, timeframe);
                if (pnl > 0) {
                    pnlMap.put(address, pnl);
                }
            } catch (Exception e) {
                log.debug("Skipping {} due to enrichment error: {}", address, e.getMessage());
            }
        }

        return pnlMap.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
