package com.ipodigest.notifier.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinnhubIpoDto {
    
    @JsonProperty("name")
    private String companyName;
    
    @JsonProperty("symbol")
    private String symbol;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("date")
    private LocalDate openDate;
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("exchange")
    private String exchange;
    
    @JsonProperty("price")
    private String priceRange; // Example: "15-17"
    
    @JsonProperty("numberOfShares")
    private Long numberOfShares;
    
    @JsonProperty("totalSharesValue")
    private BigDecimal totalSharesValue;
    
    @JsonProperty("status")
    private String status;
    
    // Custom getter methods to parse price range
    public BigDecimal getPriceLow() {
        if (priceRange == null || priceRange.isEmpty() || !priceRange.contains("-")) {
            return null;
        }
        try {
            String[] parts = priceRange.split("-");
            return new BigDecimal(parts[0].trim());
        } catch (Exception e) {
            return null;
        }
    }
    
    public BigDecimal getPriceHigh() {
        if (priceRange == null || priceRange.isEmpty() || !priceRange.contains("-")) {
            return null;
        }
        try {
            String[] parts = priceRange.split("-");
            return new BigDecimal(parts[1].trim());
        } catch (Exception e) {
            return null;
        }
    }
}


@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinnhubIpoResponse {
    @JsonProperty("ipoCalendar")
    private List<FinnhubIpoDto> ipos;
}