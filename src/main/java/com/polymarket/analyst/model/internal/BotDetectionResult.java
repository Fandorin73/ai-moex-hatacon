package com.polymarket.analyst.model.internal;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class BotDetectionResult {

    private boolean isBot;
    private double confidence;
    private List<String> reasons;
}