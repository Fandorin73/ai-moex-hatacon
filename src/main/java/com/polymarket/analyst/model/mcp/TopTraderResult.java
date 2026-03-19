package com.polymarket.analyst.model.mcp;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopTraderResult {

    @JsonProperty("profile_id")
    private String profileId;

    @JsonProperty("pnl")
    private Double pnl;

    @JsonProperty("is_bot")
    private Boolean isBot;
}