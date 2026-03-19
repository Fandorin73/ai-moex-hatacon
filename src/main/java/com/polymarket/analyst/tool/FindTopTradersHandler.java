package com.polymarket.analyst.tool;

import com.polymarket.analyst.client.DataApiClient;
import com.polymarket.analyst.model.internal.BotDetectionResult;
import com.polymarket.analyst.model.mcp.TopTraderResult;
import com.polymarket.analyst.service.BotDetectionService;
import com.polymarket.analyst.service.LeaderboardService;
import com.polymarket.analyst.service.ReportExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class FindTopTradersHandler {

    private final LeaderboardService leaderboardService;
    private final BotDetectionService botDetectionService;
    private final DataApiClient dataApiClient;
    private final ReportExportService reportExportService;

    @Tool(description = "Finds top Polymarket traders by PnL for a given timeframe with bot detection. "
            + "Returns a ranked list with profile_id, pnl, and is_bot flag.")
    public List<TopTraderResult> find_top_traders(
            @ToolParam(description = "Number of traders to return (1-50)") int limit,
            @ToolParam(description = "Timeframe: '7d', '30d', or 'all_time'") String timeframe) {

        int safeLimit = Math.max(1, Math.min(50, limit));
        String safeTimeframe = List.of("7d", "30d", "all_time").contains(timeframe) ? timeframe : "30d";

        log.info("find_top_traders: limit={}, timeframe={}", safeLimit, safeTimeframe);

        Map<String, Double> topTraders = leaderboardService.getTopTradersByPnl(safeLimit, safeTimeframe);

        List<TopTraderResult> results = topTraders.entrySet().stream()
                .map(entry -> {
                    String address = entry.getKey();
                    double pnl = entry.getValue();
                    BotDetectionResult bot = botDetectionService.detect(
                            dataApiClient.getTrades(address, 100));
                    return new TopTraderResult(address, pnl, bot.isBot());
                })
                .collect(Collectors.toList());

        reportExportService.save("test_run.json", results);
        return results;
    }
}
