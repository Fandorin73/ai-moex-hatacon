package com.polymarket.analyst.client;

import com.polymarket.analyst.model.polymarket.PositionRecord;
import com.polymarket.analyst.model.polymarket.TradeRecord;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class DataApiClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public DataApiClient(RestTemplate restTemplate,
                         @Value("${app.polymarket.data-api-base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<TradeRecord> getTrades(String userAddress, int limit) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/trades")
                    .queryParam("taker", userAddress)
                    .queryParam("limit", limit)
                    .toUriString();
            List<TradeRecord> result = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<TradeRecord>>() {}
            ).getBody();
            return result != null ? result : Collections.emptyList();
        } catch (Exception e) {
            log.warn("Failed to get trades for {}: {}", userAddress, e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<TradeRecord> getRecentGlobalTrades(int limit) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/trades")
                    .queryParam("limit", limit)
                    .toUriString();
            List<TradeRecord> result = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<TradeRecord>>() {}
            ).getBody();
            return result != null ? result : Collections.emptyList();
        } catch (Exception e) {
            log.warn("Failed to get global trades: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<PositionRecord> getPositions(String userAddress, int limit) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/positions")
                    .queryParam("user", userAddress)
                    .queryParam("limit", limit)
                    .queryParam("sizeThreshold", "0.01")
                    .toUriString();
            List<PositionRecord> result = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<PositionRecord>>() {}
            ).getBody();
            return result != null ? result : Collections.emptyList();
        } catch (Exception e) {
            log.warn("Failed to get positions for {}: {}", userAddress, e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<PositionRecord> getClosedPositions(String userAddress, int limit) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/closed-positions")
                    .queryParam("user", userAddress)
                    .queryParam("limit", limit)
                    .toUriString();
            List<PositionRecord> result = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<PositionRecord>>() {}
            ).getBody();
            return result != null ? result : Collections.emptyList();
        } catch (Exception e) {
            log.warn("Failed to get closed positions for {}: {}", userAddress, e.getMessage());
            return Collections.emptyList();
        }
    }
}
