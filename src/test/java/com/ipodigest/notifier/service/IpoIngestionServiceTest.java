package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoType;
import com.ipodigest.notifier.repository.IpoEventRepository;
import com.ipodigest.notifier.service.impl.IpoIngestionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class IpoIngestionServiceTest {

    @Mock
    private IpoWebScraperService webScraperService;
    
    @Mock
    private FinnhubApiClient finnhubApiClient;
    
    @Mock
    private IpoEventRepository ipoEventRepository;
    
    @InjectMocks
    private IpoIngestionServiceImpl ipoIngestionService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void shouldIngestIpoDataFromMultipleSources() {
        // Arrange
        List<IpoEvent> webScrapedIpos = createWebScrapedIpoEvents();
        List<IpoEvent> finnhubIpos = createFinnhubIpoEvents();
        
        when(webScraperService.scrapeIpoData()).thenReturn(webScrapedIpos);
        when(finnhubApiClient.fetchIpoCalendar()).thenReturn(finnhubIpos);
        when(ipoEventRepository.findBySymbol(any())).thenReturn(Optional.empty());
        when(ipoEventRepository.save(any(IpoEvent.class))).thenAnswer(i -> i.getArgument(0));
        
        // Act
        int ingestedCount = ipoIngestionService.ingestIpoData();
        
        // Assert
        assertEquals(4, ingestedCount); // 2 web scraped + 2 finnhub = 4 total
        verify(ipoEventRepository, times(4)).save(any(IpoEvent.class));
    }
    
    @Test
    void shouldUpdateExistingIpoEvents() {
        // Arrange
        List<IpoEvent> webScrapedIpos = new ArrayList<>();
        webScrapedIpos.add(createIpoEvent("ABC", "ABC Corp", LocalDate.now().plusDays(5), BigDecimal.valueOf(500), 
                BigDecimal.valueOf(550), "INE123X01019", IpoType.MAINBOARD));
        
        IpoEvent existingIpo = createIpoEvent("ABC", "ABC Corporation", LocalDate.now().plusDays(5), BigDecimal.valueOf(490), 
                BigDecimal.valueOf(540), "INE123X01019", IpoType.MAINBOARD);
        existingIpo.setId(1L);
        existingIpo.setCreatedAt(LocalDateTime.now().minusDays(1));
        
        when(webScraperService.scrapeIpoData()).thenReturn(webScrapedIpos);
        when(finnhubApiClient.fetchIpoCalendar()).thenReturn(new ArrayList<>());
        when(ipoEventRepository.findBySymbol("ABC")).thenReturn(Optional.of(existingIpo));
        when(ipoEventRepository.save(any(IpoEvent.class))).thenAnswer(i -> i.getArgument(0));
        
        // Act
        int ingestedCount = ipoIngestionService.ingestIpoData();
        
        // Assert
        assertEquals(1, ingestedCount);
        verify(ipoEventRepository).save(argThat(ipo -> 
            ipo.getId() == 1L &&
            "ABC Corp".equals(ipo.getCompanyName()) &&
            BigDecimal.valueOf(500).equals(ipo.getPriceLow()) &&
            BigDecimal.valueOf(550).equals(ipo.getPriceHigh())
        ));
    }
    
    @Test
    void shouldGetUpcomingIpos() {
        // Arrange
        LocalDate fromDate = LocalDate.now();
        LocalDate toDate = LocalDate.now().plusDays(7);
        
        List<IpoEvent> expectedIpos = Arrays.asList(
            createIpoEvent("XYZ", "XYZ Ltd", fromDate.plusDays(2), BigDecimal.valueOf(100), BigDecimal.valueOf(120), "INE456Y01019", IpoType.MAINBOARD),
            createIpoEvent("LMN", "LMN Inc", fromDate.plusDays(5), BigDecimal.valueOf(300), BigDecimal.valueOf(350), "INE789Z01019", IpoType.SME)
        );
        
        when(ipoEventRepository.findByOpenDateBetweenAndType(eq(fromDate), eq(toDate), eq(IpoType.MAINBOARD)))
            .thenReturn(List.of(expectedIpos.get(0)));
        
        when(ipoEventRepository.findByOpenDateBetweenAndType(eq(fromDate), eq(toDate), eq(IpoType.SME)))
            .thenReturn(List.of(expectedIpos.get(1)));
            
        when(ipoEventRepository.findByOpenDateBetween(eq(fromDate), eq(toDate)))
            .thenReturn(expectedIpos);
        
        // Act & Assert
        List<IpoEvent> mainboardIpos = ipoIngestionService.getUpcomingIpos(fromDate, toDate, IpoType.MAINBOARD);
        List<IpoEvent> smeIpos = ipoIngestionService.getUpcomingIpos(fromDate, toDate, IpoType.SME);
        List<IpoEvent> allIpos = ipoIngestionService.getUpcomingIpos(fromDate, toDate, null);
        
        assertEquals(1, mainboardIpos.size());
        assertEquals("XYZ", mainboardIpos.get(0).getSymbol());
        
        assertEquals(1, smeIpos.size());
        assertEquals("LMN", smeIpos.get(0).getSymbol());
        
        assertEquals(2, allIpos.size());
    }
    
    private List<IpoEvent> createWebScrapedIpoEvents() {
        List<IpoEvent> ipos = new ArrayList<>();
        ipos.add(createIpoEvent("XYZ", "XYZ Ltd", LocalDate.now().plusDays(2), BigDecimal.valueOf(100), 
                BigDecimal.valueOf(120), "INE456Y01019", IpoType.MAINBOARD));
        ipos.add(createIpoEvent("LMN", "LMN Inc", LocalDate.now().plusDays(5), BigDecimal.valueOf(300), 
                BigDecimal.valueOf(350), "INE789Z01019", IpoType.SME));
        return ipos;
    }
    
    private List<IpoEvent> createFinnhubIpoEvents() {
        List<IpoEvent> ipos = new ArrayList<>();
        ipos.add(createIpoEvent("PQR", "PQR Technologies", LocalDate.now().plusDays(10), BigDecimal.valueOf(200), 
                BigDecimal.valueOf(250), "INE321A01019", IpoType.MAINBOARD));
        ipos.add(createIpoEvent("DEF", "DEF Services", LocalDate.now().plusDays(15), BigDecimal.valueOf(150), 
                BigDecimal.valueOf(180), "INE654B01019", IpoType.SME));
        return ipos;
    }
    
    private IpoEvent createIpoEvent(String symbol, String companyName, LocalDate openDate, BigDecimal priceLow, 
            BigDecimal priceHigh, String isin, IpoType type) {
        IpoEvent ipo = new IpoEvent();
        ipo.setSymbol(symbol);
        ipo.setCompanyName(companyName);
        ipo.setOpenDate(openDate);
        ipo.setCloseDate(openDate.plusDays(3));
        ipo.setListingDate(openDate.plusDays(7));
        ipo.setPriceLow(priceLow);
        ipo.setPriceHigh(priceHigh);
        ipo.setIsin(isin);
        ipo.setLotSize(10);
        ipo.setIssueSize(BigDecimal.valueOf(1000000000));
        ipo.setType(type);
        ipo.setCreatedAt(LocalDateTime.now());
        ipo.setUpdatedAt(LocalDateTime.now());
        ipo.setSource("TEST");
        return ipo;
    }
}