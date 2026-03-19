package com.polymarket.analyst.tool;

import com.polymarket.analyst.model.mcp.BatchReportEntry;
import com.polymarket.analyst.model.mcp.StrategyAnalysisResult;
import com.polymarket.analyst.service.ReportExportService;
import com.polymarket.analyst.service.StrategyAnalysisService;
import com.polymarket.analyst.service.TraderEnrichmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class GenerateBatchReportHandler {

    private final StrategyAnalysisService strategyAnalysisService;
    private final TraderEnrichmentService enrichmentService;
    private final ReportExportService reportExportService;

    @Tool(description = "Generates a comparative performance report for a batch of Polymarket traders. "
            + "Analyzes each profile and returns pnl, risk_level, success_score, and is_bot for each.")
    public List<BatchReportEntry> generate_batch_report(
            @ToolParam(description = "List of trader profile_ids (wallet addresses or @usernames)")
            List<String> profile_ids) {

        log.info("generate_batch_report: {} profiles", profile_ids.size());

        List<BatchReportEntry> entries = profile_ids.stream()
                .map(profileId -> {
                    try {
                        StrategyAnalysisResult analysis = strategyAnalysisService.analyze(profileId);
                        double pnl = enrichmentService.computeTotalPnl(profileId, "all_time");
                        return BatchReportEntry.builder()
                                .profileId(profileId)
                                .pnl(pnl)
                                .riskLevel(analysis.getRiskLevel())
                                .successScore(analysis.getSuccessScore())
                                .isBot(analysis.getIsBot())
                                .build();
                    } catch (Exception e) {
                        log.warn("Failed to analyze {}: {}", profileId, e.getMessage());
                        return BatchReportEntry.builder()
                                .profileId(profileId)
                                .pnl(0.0)
                                .riskLevel("Medium")
                                .successScore(5)
                                .isBot(false)
                                .build();
                    }
                })
                .collect(Collectors.toList());

        reportExportService.save("performance_report.json", entries);
        return entries;
    }
}
