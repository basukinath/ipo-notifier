package com.ipodigest.notifier.controller;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.service.IpoIngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/ipos")
@RequiredArgsConstructor
@Slf4j
public class IpoController {
    
    private final IpoIngestionService ipoIngestionService;
    

    @GetMapping
    public ResponseEntity<List<IpoEvent>> getIpos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String type) {
        
        // Default to today if from is not provided
        LocalDate fromDate = Optional.ofNullable(from).orElse(LocalDate.now());
        
        // Default to 7 days from now if to is not provided
        LocalDate toDate = Optional.ofNullable(to).orElse(fromDate.plusDays(7));
        
        log.info("Getting IPO data from {} to {}, type: {}", fromDate, toDate, type);
        
        // Get IPOs from database or fetch if needed
        List<IpoEvent> ipos = ipoIngestionService.fetchAndMergeAllSources(fromDate, toDate);
        
        // Filter by type if specified
        if (type != null && !type.isEmpty()) {
            IpoEvent.IpoType ipoType = IpoEvent.IpoType.valueOf(type.toUpperCase());
            ipos = ipos.stream()
                    .filter(ipo -> ipo.getType() == ipoType)
                    .toList();
        }
        
        return ResponseEntity.ok(ipos);
    }
    

    @GetMapping("/refresh")
    public ResponseEntity<List<IpoEvent>> refreshIpos(
            @RequestParam(defaultValue = "false") boolean forceRefresh) {
        
        log.info("Manually refreshing IPO data, forceRefresh: {}", forceRefresh);
        List<IpoEvent> ipos = ipoIngestionService.refreshIpoData(forceRefresh);
        
        return ResponseEntity.ok(ipos);
    }
}