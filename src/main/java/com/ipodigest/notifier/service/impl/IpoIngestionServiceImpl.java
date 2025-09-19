package com.ipodigest.notifier.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipodigest.notifier.dto.FinnhubIpoDto;
import com.ipodigest.notifier.dto.FinnhubIpoResponse;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.repository.IpoEventRepository;
import com.ipodigest.notifier.service.FinnhubApiClient;
import com.ipodigest.notifier.service.IpoIngestionService;
import com.ipodigest.notifier.service.IpoWebScraperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class IpoIngestionServiceImpl implements IpoIngestionService {
    
    private final FinnhubApiClient finnhubApiClient;
    private final IpoWebScraperService webScraperService;
    private final IpoEventRepository ipoEventRepository;
    private final ObjectMapper objectMapper;
    
    @Value("${app.use-mock-data:false}")
    private boolean useMockData;
    
    @Override
    @Transactional(readOnly = true)
    public List<IpoEvent> fetchFromPrimarySource(LocalDate fromDate, LocalDate toDate) {
        log.info("Fetching IPO data from primary source (Finnhub) for period {} to {}", fromDate, toDate);
        
        try {
            FinnhubIpoResponse response;
            if (useMockData) {
                response = createMockFinnhubResponse();
            } else {
                response = finnhubApiClient.getIpoCalendar(fromDate, toDate);
            }
            
            if (response == null || response.getIpos() == null) {
                log.warn("No IPO data received from Finnhub");
                return Collections.emptyList();
            }
            
            return response.getIpos().stream()
                    .map(this::mapFinnhubDtoToIpoEvent)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching IPO data from primary source: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<IpoEvent> fetchFromSecondarySource(LocalDate fromDate, LocalDate toDate) {
        log.info("Fetching IPO data from secondary sources for period {} to {}", fromDate, toDate);
        
        try {
            List<IpoEvent> events;
            if (useMockData) {
                events = createMockSecondarySourceEvents();
            } else {
                events = webScraperService.scrapeFromAllSources();
            }
            
            // Filter events by date range
            return events.stream()
                    .filter(e -> isEventInDateRange(e, fromDate, toDate))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching IPO data from secondary sources: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    @Override
    @Transactional
    public List<IpoEvent> fetchAndMergeAllSources(LocalDate fromDate, LocalDate toDate) {
        log.info("Fetching and merging IPO data from all sources for period {} to {}", fromDate, toDate);
        
        // Get IPO events from all sources
        List<IpoEvent> primaryEvents = fetchFromPrimarySource(fromDate, toDate);
        List<IpoEvent> secondaryEvents = fetchFromSecondarySource(fromDate, toDate);
        
        // Combine all events and generate fingerprints
        List<IpoEvent> allEvents = new ArrayList<>();
        allEvents.addAll(primaryEvents);
        allEvents.addAll(secondaryEvents);
        
        // Process each event: check if it exists, update or insert
        List<IpoEvent> mergedEvents = new ArrayList<>();
        for (IpoEvent event : allEvents) {
            try {
                // Generate fingerprint for the event
                String fingerprint = generateFingerprint(event);
                event.setHashFingerprint(fingerprint);
                
                // Check if this IPO already exists in our database
                Optional<IpoEvent> existingEvent = ipoEventRepository.findByHashFingerprint(fingerprint);
                
                if (existingEvent.isPresent()) {
                    // Update the existing event with any new information
                    IpoEvent updatedEvent = mergeIpoEvents(existingEvent.get(), event);
                    updatedEvent.setLastVerifiedAt(LocalDateTime.now());
                    mergedEvents.add(ipoEventRepository.save(updatedEvent));
                    log.debug("Updated existing IPO: {}", updatedEvent.getCompanyName());
                } else {
                    // This is a new IPO, save it to database
                    event.setLastVerifiedAt(LocalDateTime.now());
                    mergedEvents.add(ipoEventRepository.save(event));
                    log.debug("Added new IPO: {}", event.getCompanyName());
                }
            } catch (Exception e) {
                log.error("Error processing IPO event for {}: {}", 
                        event.getCompanyName(), e.getMessage(), e);
            }
        }
        
        log.info("Successfully merged and saved {} IPO events", mergedEvents.size());
        return mergedEvents;
    }
    
    @Override
    public String generateFingerprint(IpoEvent ipoEvent) {
        try {
            // Create a unique string combining several key attributes
            String key = ipoEvent.getCompanyName() + "|" +
                    (ipoEvent.getSymbol() != null ? ipoEvent.getSymbol() : "") + "|" +
                    ipoEvent.getType().toString() + "|" +
                    (ipoEvent.getOpenDate() != null ? ipoEvent.getOpenDate().toString() : "");
            
            // Generate SHA-256 hash
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(key.getBytes(StandardCharsets.UTF_8));
            
            // Convert hash to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("Error generating fingerprint for IPO: {}", e.getMessage(), e);
            // Fallback to a simpler hash if SHA-256 is unavailable
            return String.valueOf(ipoEvent.getCompanyName().hashCode());
        }
    }
    
    @Override
    @Transactional
    public List<IpoEvent> refreshIpoData(boolean forceRefresh) {
        // Calculate a reasonable window for upcoming IPOs (e.g., next 30 days)
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(30);
        
        log.info("Refreshing IPO data from {} to {}, forceRefresh={}", today, endDate, forceRefresh);
        return fetchAndMergeAllSources(today, endDate);
    }
    

    private IpoEvent mapFinnhubDtoToIpoEvent(FinnhubIpoDto dto) {
        if (dto.getCompanyName() == null || dto.getCompanyName().isBlank()) {
            return null;
        }
        
        IpoEvent event = IpoEvent.builder()
                .companyName(dto.getCompanyName())
                .symbol(dto.getSymbol())
                .openDate(dto.getOpenDate())
                // Assuming close date is typically a few days after open date
                .closeDate(dto.getOpenDate() != null ? dto.getOpenDate().plusDays(3) : null)
                .priceBandMin(dto.getPriceLow())
                .priceBandMax(dto.getPriceHigh())
                .type(IpoEvent.IpoType.MAINBOARD) // Default to MAINBOARD, to be refined later
                .build();
        
        // Set issue size if available
        event.setIssueSize(dto.getTotalSharesValue());
        
        // Add the exchange information
        if (dto.getExchange() != null && !dto.getExchange().isBlank()) {
            event.setExchanges(List.of(dto.getExchange()));
        }
        
        // Set status based on dates
        event.setStatus(determineStatusFromDates(event.getOpenDate(), event.getCloseDate()));
        
        // Add source URL
        event.setSourceUrls(List.of("https://finnhub.io/"));
        
        return event;
    }
    

    private IpoEvent.IpoStatus determineStatusFromDates(LocalDate openDate, LocalDate closeDate) {
        LocalDate today = LocalDate.now();
        
        if (openDate == null) {
            return IpoEvent.IpoStatus.PLANNED;
        }
        
        if (openDate.isAfter(today)) {
            return IpoEvent.IpoStatus.UPCOMING;
        }
        
        if (closeDate == null || closeDate.isAfter(today) || closeDate.isEqual(today)) {
            return IpoEvent.IpoStatus.OPEN;
        }
        
        return IpoEvent.IpoStatus.CLOSED;
    }
    

    private boolean isEventInDateRange(IpoEvent event, LocalDate fromDate, LocalDate toDate) {
        if (event.getOpenDate() == null) {
            return false;
        }
        
        return !event.getOpenDate().isBefore(fromDate) && !event.getOpenDate().isAfter(toDate);
    }
    

    private IpoEvent mergeIpoEvents(IpoEvent existing, IpoEvent incoming) {
        // Keep the ID and created timestamp from existing record
        incoming.setId(existing.getId());
        incoming.setCreatedAt(existing.getCreatedAt());
        
        // Company name and symbol - prefer existing unless null
        incoming.setCompanyName(existing.getCompanyName() != null ? 
                existing.getCompanyName() : incoming.getCompanyName());
        
        incoming.setSymbol(incoming.getSymbol() != null ? 
                incoming.getSymbol() : existing.getSymbol());
        
        // Dates - prefer incoming if they're not null
        incoming.setOpenDate(incoming.getOpenDate() != null ? 
                incoming.getOpenDate() : existing.getOpenDate());
        
        incoming.setCloseDate(incoming.getCloseDate() != null ? 
                incoming.getCloseDate() : existing.getCloseDate());
        
        // Price band - prefer incoming if they're not null
        incoming.setPriceBandMin(incoming.getPriceBandMin() != null ? 
                incoming.getPriceBandMin() : existing.getPriceBandMin());
        
        incoming.setPriceBandMax(incoming.getPriceBandMax() != null ? 
                incoming.getPriceBandMax() : existing.getPriceBandMax());
        
        // Lot size - prefer incoming if not null
        incoming.setLotSize(incoming.getLotSize() != null ? 
                incoming.getLotSize() : existing.getLotSize());
        
        // Issue size - prefer incoming if not null
        incoming.setIssueSize(incoming.getIssueSize() != null ? 
                incoming.getIssueSize() : existing.getIssueSize());
        
        // Exchanges - combine both lists without duplicates
        Set<String> exchanges = new HashSet<>();
        if (existing.getExchanges() != null) {
            exchanges.addAll(existing.getExchanges());
        }
        if (incoming.getExchanges() != null) {
            exchanges.addAll(incoming.getExchanges());
        }
        incoming.setExchanges(new ArrayList<>(exchanges));
        
        // Registrar - prefer incoming if not null
        incoming.setRegistrar(incoming.getRegistrar() != null ? 
                incoming.getRegistrar() : existing.getRegistrar());
        
        // Status - prefer OPEN > UPCOMING > CLOSED > PLANNED
        incoming.setStatus(determineHighestPriorityStatus(existing.getStatus(), incoming.getStatus()));
        
        // Source URLs - combine both lists without duplicates
        Set<String> sourceUrls = new HashSet<>();
        if (existing.getSourceUrls() != null) {
            sourceUrls.addAll(existing.getSourceUrls());
        }
        if (incoming.getSourceUrls() != null) {
            sourceUrls.addAll(incoming.getSourceUrls());
        }
        incoming.setSourceUrls(new ArrayList<>(sourceUrls));
        
        return incoming;
    }
    

    private IpoEvent.IpoStatus determineHighestPriorityStatus(
            IpoEvent.IpoStatus status1, IpoEvent.IpoStatus status2) {
        if (status1 == IpoEvent.IpoStatus.OPEN || status2 == IpoEvent.IpoStatus.OPEN) {
            return IpoEvent.IpoStatus.OPEN;
        }
        if (status1 == IpoEvent.IpoStatus.UPCOMING || status2 == IpoEvent.IpoStatus.UPCOMING) {
            return IpoEvent.IpoStatus.UPCOMING;
        }
        if (status1 == IpoEvent.IpoStatus.CLOSED || status2 == IpoEvent.IpoStatus.CLOSED) {
            return IpoEvent.IpoStatus.CLOSED;
        }
        return IpoEvent.IpoStatus.PLANNED;
    }
    

    private FinnhubIpoResponse createMockFinnhubResponse() {
        List<FinnhubIpoDto> mockIpos = new ArrayList<>();
        
        // Mock IPO 1
        FinnhubIpoDto ipo1 = new FinnhubIpoDto();
        ipo1.setCompanyName("Tech Innovations Ltd");
        ipo1.setSymbol("TECHIN");
        ipo1.setOpenDate(LocalDate.now().plusDays(5));
        ipo1.setExchange("NSE");
        ipo1.setPriceRange("180-195");
        ipo1.setNumberOfShares(10000000L);
        ipo1.setTotalSharesValue(new BigDecimal("1950000000.00"));
        mockIpos.add(ipo1);
        
        // Mock IPO 2
        FinnhubIpoDto ipo2 = new FinnhubIpoDto();
        ipo2.setCompanyName("Global Pharma Solutions");
        ipo2.setSymbol("GPHARMA");
        ipo2.setOpenDate(LocalDate.now().plusDays(10));
        ipo2.setExchange("BSE, NSE");
        ipo2.setPriceRange("300-330");
        ipo2.setNumberOfShares(15000000L);
        ipo2.setTotalSharesValue(new BigDecimal("4950000000.00"));
        mockIpos.add(ipo2);
        
        // Mock IPO 3 (currently open)
        FinnhubIpoDto ipo3 = new FinnhubIpoDto();
        ipo3.setCompanyName("Renewable Energy Corp");
        ipo3.setSymbol("RENEW");
        ipo3.setOpenDate(LocalDate.now());
        ipo3.setExchange("NSE");
        ipo3.setPriceRange("210-240");
        ipo3.setNumberOfShares(12000000L);
        ipo3.setTotalSharesValue(new BigDecimal("2880000000.00"));
        mockIpos.add(ipo3);
        
        FinnhubIpoResponse response = new FinnhubIpoResponse();
        response.setIpos(mockIpos);
        return response;
    }
    

    private List<IpoEvent> createMockSecondarySourceEvents() {
        List<IpoEvent> mockEvents = new ArrayList<>();
        
        // Mock IPO 1 (has additional data not in primary source)
        IpoEvent ipo1 = IpoEvent.builder()
                .companyName("Tech Innovations Ltd")
                .symbol("TECHIN")
                .type(IpoEvent.IpoType.MAINBOARD)
                .openDate(LocalDate.now().plusDays(5))
                .closeDate(LocalDate.now().plusDays(7))
                .priceBandMin(new BigDecimal("180"))
                .priceBandMax(new BigDecimal("195"))
                .lotSize(60)
                .issueSize(new BigDecimal("1950000000.00"))
                .registrar("Link Intime India Pvt Ltd")
                .status(IpoEvent.IpoStatus.UPCOMING)
                .build();
        ipo1.setExchanges(Arrays.asList("NSE", "BSE"));
        ipo1.setSourceUrls(Arrays.asList("https://ipowatch.in/", "https://www.icicidirect.com/ipo"));
        mockEvents.add(ipo1);
        
        // Mock IPO 4 (not in primary source)
        IpoEvent ipo4 = IpoEvent.builder()
                .companyName("India Manufacturing SME")
                .type(IpoEvent.IpoType.SME)
                .openDate(LocalDate.now().plusDays(3))
                .closeDate(LocalDate.now().plusDays(5))
                .priceBandMin(new BigDecimal("120"))
                .priceBandMax(new BigDecimal("130"))
                .lotSize(1000)
                .issueSize(new BigDecimal("150000000.00"))
                .registrar("Karvy Fintech Pvt Ltd")
                .status(IpoEvent.IpoStatus.UPCOMING)
                .build();
        ipo4.setExchanges(Arrays.asList("NSE SME"));
        ipo4.setSourceUrls(Arrays.asList("https://ipowatch.in/"));
        mockEvents.add(ipo4);
        
        return mockEvents;
    }
}