package com.ipodigest.notifier.service.impl;

import com.ipodigest.notifier.dto.FinnhubIpoResponse;
import com.ipodigest.notifier.service.FinnhubApiClient;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class FinnhubApiClientImpl implements FinnhubApiClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${app.finnhub.api.key}")
    private String apiKey;
    
    @Value("${app.finnhub.api.url}")
    private String baseUrl;
    

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Override
    @Retry(name = "finnhubRetry")
    public FinnhubIpoResponse getIpoCalendar(LocalDate fromDate, LocalDate toDate) {
        log.info("Fetching IPO calendar data from Finnhub API for period: {} to {}", fromDate, toDate);
        
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("token", apiKey)
                .queryParam("from", fromDate.format(DATE_FORMATTER))
                .queryParam("to", toDate.format(DATE_FORMATTER))
                .toUriString();
        
        try {
            FinnhubIpoResponse response = restTemplate.getForObject(url, FinnhubIpoResponse.class);
            log.info("Successfully fetched {} IPOs from Finnhub", response != null ? 
                    (response.getIpos() != null ? response.getIpos().size() : 0) : 0);
            return response;
        } catch (Exception e) {
            log.error("Error fetching IPO calendar data from Finnhub: {}", e.getMessage(), e);
            throw e;
        }
    }
}