package com.polymarket.analyst.model.polymarket;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TradeRecord {

    @JsonProperty("proxyWallet")
    private String proxyWallet;

    @JsonProperty("side")
    private String side;

    @JsonProperty("asset")
    private String asset;

    @JsonProperty("conditionId")
    private String conditionId;

    @JsonProperty("size")
    private Double size;

    @JsonProperty("price")
    private Double price;

    @JsonProperty("timestamp")
    private Long timestamp;

    @JsonProperty("title")
    private String title;

    @JsonProperty("outcome")
    private String outcome;

    @JsonProperty("transactionHash")
    private String transactionHash;

    @JsonProperty("name")
    private String name;
}