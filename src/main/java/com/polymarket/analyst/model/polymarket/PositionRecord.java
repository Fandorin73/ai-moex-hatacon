package com.polymarket.analyst.model.polymarket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PositionRecord {

    @JsonProperty("proxyWallet")
    private String proxyWallet;

    @JsonProperty("asset")
    private String asset;

    @JsonProperty("conditionId")
    private String conditionId;

    @JsonProperty("size")
    private Double size;

    @JsonProperty("avgPrice")
    private Double avgPrice;

    @JsonProperty("initialValue")
    private Double initialValue;

    @JsonProperty("currentValue")
    private Double currentValue;

    @JsonProperty("cashPnl")
    private Double cashPnl;

    @JsonProperty("percentPnl")
    private Double percentPnl;

    @JsonProperty("totalBought")
    private Double totalBought;

    @JsonProperty("realizedPnl")
    private Double realizedPnl;

    @JsonProperty("title")
    private String title;

    @JsonProperty("outcome")
    private String outcome;

    @JsonProperty("endDate")
    private String endDate;
}