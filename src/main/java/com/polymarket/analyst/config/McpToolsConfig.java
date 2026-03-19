package com.polymarket.analyst.config;

import com.polymarket.analyst.tool.AnalyzeTraderStrategyHandler;
import com.polymarket.analyst.tool.FindTopTradersHandler;
import com.polymarket.analyst.tool.GenerateBatchReportHandler;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolsConfig {

    @Bean
    public ToolCallbackProvider mcpToolCallbacks(FindTopTradersHandler findTopTradersHandler,
                                                  AnalyzeTraderStrategyHandler analyzeTraderStrategyHandler,
                                                  GenerateBatchReportHandler generateBatchReportHandler) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(findTopTradersHandler, analyzeTraderStrategyHandler, generateBatchReportHandler)
                .build();
    }
}
