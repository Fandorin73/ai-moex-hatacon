package com.polymarket.analyst.model.mcp;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchReportEntry {

    @JsonProperty("profile_id")
    private String profileId;

    @JsonProperty("pnl")
    private Double pnl;

    @JsonProperty("risk_level")
    private String riskLevel;

    @JsonProperty("success_score")
    private Integer successScore;

    @JsonProperty("is_bot")
    private Boolean isBot;
}