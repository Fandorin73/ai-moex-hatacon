package com.polymarket.analyst.model.internal;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TraderProfile {

    private String address;
    private double totalPnl;
    private int tradeCount;
    private double tradesPerDay;
    private double priceStdDev;
    private double sizeStdDev;
    private double intervalStdDev;
    private List<String> marketCategories;
    private double winRate;
}