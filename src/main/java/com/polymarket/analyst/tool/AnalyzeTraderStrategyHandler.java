package com.polymarket.analyst.tool;

import com.polymarket.analyst.model.mcp.StrategyAnalysisResult;
import com.polymarket.analyst.service.ReportExportService;
import com.polymarket.analyst.service.StrategyAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnalyzeTraderStrategyHandler {

    private final StrategyAnalysisService strategyAnalysisService;
    private final ReportExportService reportExportService;

    @Tool(description = "Analyzes the trading strategy of a specific Polymarket trader using AI. "
            + "Returns strategy description, risk level (Low/Medium/High), risk justification, "
            + "success score (1-10), and bot detection flag. "
            + "profile_id can be a wallet address (0x...) or a Polymarket username (@handle).")
    public StrategyAnalysisResult analyze_trader_strategy(
            @ToolParam(description = "Trader profile id: wallet address (0x...) or @username") String profile_id) {

        log.info("analyze_trader_strategy: profile_id={}", profile_id);

        StrategyAnalysisResult result = strategyAnalysisService.analyze(profile_id);
        reportExportService.save("my_report.json", result);
        return result;
    }
}
