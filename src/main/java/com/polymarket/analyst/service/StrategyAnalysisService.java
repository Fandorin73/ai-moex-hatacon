package com.polymarket.analyst.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.polymarket.analyst.client.AnthropicApiClient;
import com.polymarket.analyst.client.DataApiClient;
import com.polymarket.analyst.model.internal.BotDetectionResult;
import com.polymarket.analyst.model.internal.TraderProfile;
import com.polymarket.analyst.model.mcp.StrategyAnalysisResult;
import com.polymarket.analyst.model.polymarket.TradeRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StrategyAnalysisService {

    private final DataApiClient dataApiClient;
    private final TraderEnrichmentService enrichmentService;
    private final BotDetectionService botDetectionService;
    private final AnthropicApiClient anthropicApiClient;
    private final ObjectMapper objectMapper;

    public StrategyAnalysisResult analyze(String profileId) {
        List<TradeRecord> trades = dataApiClient.getTrades(profileId, 50);
        TraderProfile profile = enrichmentService.buildProfile(profileId, "all_time");
        BotDetectionResult botResult = botDetectionService.detect(trades);

        String systemPrompt = """
                You are an expert trading strategy analyst for Polymarket prediction markets.
                Analyze trader data and respond with ONLY valid JSON, no other text.
                """;

        String userMessage = buildPrompt(profileId, profile, trades);
        String rawResponse = anthropicApiClient.complete(systemPrompt, userMessage);

        return parseResponse(rawResponse, profileId, botResult.isBot());
    }

    private String buildPrompt(String profileId, TraderProfile profile, List<TradeRecord> trades) {
        String sampleTrades = trades.stream()
                .limit(10)
                .map(t -> String.format("  - %s | side=%s | price=%.3f | size=%.2f",
                        t.getTitle() != null ? t.getTitle() : "unknown",
                        t.getSide(),
                        t.getPrice() != null ? t.getPrice() : 0.0,
                        t.getSize() != null ? t.getSize() : 0.0))
                .collect(Collectors.joining("\n"));

        String categories = profile.getMarketCategories().isEmpty()
                ? "unknown"
                : String.join(", ", profile.getMarketCategories());

        return String.format("""
                Trader address: %s
                Total PnL: $%.2f
                Trade count: %d
                Trades per day: %.1f
                Win rate: %.1f%%
                Market categories: %s

                Recent trades sample:
                %s

                Respond with JSON only:
                {
                  "strategy_description": "max 500 chars describing the strategy",
                  "risk_level": "Low|Medium|High",
                  "risk_justification": "brief justification",
                  "success_score": <integer 1-10>
                }
                """,
                profileId,
                profile.getTotalPnl(),
                profile.getTradeCount(),
                profile.getTradesPerDay(),
                profile.getWinRate(),
                categories,
                sampleTrades.isBlank() ? "  No trades available" : sampleTrades);
    }

    private StrategyAnalysisResult parseResponse(String raw, String profileId, boolean isBot) {
        try {
            String json = extractJson(raw);
            JsonNode node = objectMapper.readTree(json);

            String description = node.path("strategy_description").asText("No description available");
            if (description.length() > 500) {
                description = description.substring(0, 497) + "...";
            }

            String riskLevel = node.path("risk_level").asText("Medium");
            if (!List.of("Low", "Medium", "High").contains(riskLevel)) {
                riskLevel = "Medium";
            }

            int successScore = node.path("success_score").asInt(5);
            successScore = Math.max(1, Math.min(10, successScore));

            return StrategyAnalysisResult.builder()
                    .profileId(profileId)
                    .strategyDescription(description)
                    .riskLevel(riskLevel)
                    .riskJustification(node.path("risk_justification").asText(""))
                    .successScore(successScore)
                    .isBot(isBot)
                    .build();
        } catch (Exception e) {
            log.error("Failed to parse Claude response for {}: {}", profileId, e.getMessage());
            return StrategyAnalysisResult.builder()
                    .profileId(profileId)
                    .strategyDescription("Analysis unavailable due to parsing error.")
                    .riskLevel("Medium")
                    .riskJustification("Could not determine risk level.")
                    .successScore(5)
                    .isBot(isBot)
                    .build();
        }
    }

    private String extractJson(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }
}
