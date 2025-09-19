package com.ipodigest.notifier.service.impl;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.service.IpoWebScraperService;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class IpoWebScraperServiceImpl implements IpoWebScraperService {
    
    private static final String IPO_WATCH_URL = "https://ipowatch.in/upcoming-ipo-calendar-ipo-list/";
    private static final String ICICI_DIRECT_URL = "https://www.icicidirect.com/ipo";
    private static final String ZERODHA_URL = "https://zerodha.com/ipo/";
    
    // Various date formats seen on different websites
    private static final List<DateTimeFormatter> DATE_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH)
    );
    
    // Pattern to extract price band
    private static final Pattern PRICE_PATTERN = Pattern.compile("(\\d+(\\.\\d+)?)\\s*-\\s*(\\d+(\\.\\d+)?)");
    
    @Override
    @Retry(name = "webScraperRetry")
    public List<IpoEvent> scrapeFromIpoWatch() {
        log.info("Scraping IPO data from IPOWatch");
        List<IpoEvent> ipoEvents = new ArrayList<>();
        
        try {
            Document doc = Jsoup.connect(IPO_WATCH_URL).get();
            Elements tables = doc.select("table.tablepress");
            
            if (tables.isEmpty()) {
                log.warn("No tables found on IPOWatch page");
                return ipoEvents;
            }
            
            Element table = tables.first();
            Elements rows = table.select("tbody tr");
            
            for (Element row : rows) {
                Elements cells = row.select("td");
                if (cells.size() < 5) {
                    continue;
                }
                
                try {
                    String companyName = cells.get(0).text().trim();
                    String priceRange = cells.get(1).text().trim();
                    String lotSize = cells.get(2).text().trim();
                    String dateRange = cells.get(3).text().trim();
                    String status = cells.get(4).text().trim();
                    
                    IpoEvent.IpoStatus ipoStatus = parseIpoStatus(status);
                    Pair<BigDecimal, BigDecimal> priceBand = extractPriceBand(priceRange);
                    Pair<LocalDate, LocalDate> dates = extractDateRange(dateRange);
                    Integer lot = extractLotSize(lotSize);
                    
                    if (companyName.isEmpty() || ipoStatus == null) {
                        continue;
                    }
                    
                    IpoEvent ipoEvent = IpoEvent.builder()
                            .companyName(companyName)
                            .priceBandMin(priceBand.getFirst())
                            .priceBandMax(priceBand.getSecond())
                            .lotSize(lot)
                            .openDate(dates.getFirst())
                            .closeDate(dates.getSecond())
                            .status(ipoStatus)
                            .type(determineIpoType(companyName))
                            .build();
                    
                    List<String> sourceUrls = new ArrayList<>();
                    sourceUrls.add(IPO_WATCH_URL);
                    ipoEvent.setSourceUrls(sourceUrls);
                    
                    ipoEvents.add(ipoEvent);
                } catch (Exception e) {
                    log.warn("Error parsing row from IPOWatch: {}", e.getMessage());
                }
            }
        } catch (IOException e) {
            log.error("Error scraping IPO data from IPOWatch: {}", e.getMessage(), e);
        }
        
        log.info("Found {} IPOs from IPOWatch", ipoEvents.size());
        return ipoEvents;
    }
    
    @Override
    @Retry(name = "webScraperRetry")
    public List<IpoEvent> scrapeFromIciciDirect() {
        log.info("Scraping IPO data from ICICIDirect");
        List<IpoEvent> ipoEvents = new ArrayList<>();
        
        try {
            Document doc = Jsoup.connect(ICICI_DIRECT_URL).get();
            // Implementation similar to IPOWatch with site-specific selectors
            // This is a placeholder for the actual implementation
            log.info("Scraped data from ICICIDirect - Implementation pending");
        } catch (IOException e) {
            log.error("Error scraping IPO data from ICICIDirect: {}", e.getMessage(), e);
        }
        
        return ipoEvents;
    }
    
    @Override
    @Retry(name = "webScraperRetry")
    public List<IpoEvent> scrapeFromZerodha() {
        log.info("Scraping IPO data from Zerodha");
        List<IpoEvent> ipoEvents = new ArrayList<>();
        
        try {
            Document doc = Jsoup.connect(ZERODHA_URL).get();
            // Implementation similar to IPOWatch with site-specific selectors
            // This is a placeholder for the actual implementation
            log.info("Scraped data from Zerodha - Implementation pending");
        } catch (IOException e) {
            log.error("Error scraping IPO data from Zerodha: {}", e.getMessage(), e);
        }
        
        return ipoEvents;
    }
    
    @Override
    public List<IpoEvent> scrapeFromAllSources() {
        List<IpoEvent> allEvents = new ArrayList<>();
        
        // Scrape from all sources and combine the results
        allEvents.addAll(scrapeFromIpoWatch());
        allEvents.addAll(scrapeFromIciciDirect());
        allEvents.addAll(scrapeFromZerodha());
        
        log.info("Scraped a total of {} IPOs from all secondary sources", allEvents.size());
        return allEvents;
    }
    

    private IpoEvent.IpoType determineIpoType(String companyName) {
        // This is a simplified logic. In a real implementation, this might be more sophisticated
        // or fetch additional information from the page.
        return companyName.toLowerCase().contains("sme") ? 
                IpoEvent.IpoType.SME : IpoEvent.IpoType.MAINBOARD;
    }
    

    private IpoEvent.IpoStatus parseIpoStatus(String statusText) {
        String status = statusText.toLowerCase();
        if (status.contains("upcoming") || status.contains("announced")) {
            return IpoEvent.IpoStatus.UPCOMING;
        } else if (status.contains("open")) {
            return IpoEvent.IpoStatus.OPEN;
        } else if (status.contains("closed") || status.contains("listing")) {
            return IpoEvent.IpoStatus.CLOSED;
        } else {
            return IpoEvent.IpoStatus.PLANNED;
        }
    }
    

    private Pair<BigDecimal, BigDecimal> extractPriceBand(String priceText) {
        Matcher matcher = PRICE_PATTERN.matcher(priceText);
        if (matcher.find()) {
            try {
                BigDecimal low = new BigDecimal(matcher.group(1));
                BigDecimal high = new BigDecimal(matcher.group(3));
                return new Pair<>(low, high);
            } catch (NumberFormatException e) {
                log.warn("Failed to parse price band from text: {}", priceText);
            }
        }
        return new Pair<>(null, null);
    }
    

    private Pair<LocalDate, LocalDate> extractDateRange(String dateText) {
        String[] parts = dateText.split("-|to");
        if (parts.length >= 2) {
            LocalDate start = parseDate(parts[0].trim());
            LocalDate end = parseDate(parts[1].trim());
            return new Pair<>(start, end);
        }
        return new Pair<>(null, null);
    }
    

    private Integer extractLotSize(String lotText) {
        try {
            String numericPart = lotText.replaceAll("[^0-9]", "");
            return Integer.parseInt(numericPart);
        } catch (NumberFormatException e) {
            log.warn("Failed to parse lot size from text: {}", lotText);
            return null;
        }
    }
    

    private LocalDate parseDate(String dateString) {
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(dateString, formatter);
            } catch (Exception ignored) {
                // Try the next formatter
            }
        }
        log.warn("Failed to parse date from string: {}", dateString);
        return null;
    }
    

    private static class Pair<F, S> {
        private final F first;
        private final S second;
        
        public Pair(F first, S second) {
            this.first = first;
            this.second = second;
        }
        
        public F getFirst() {
            return first;
        }
        
        public S getSecond() {
            return second;
        }
    }
}