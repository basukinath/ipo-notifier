package com.ipodigest.notifier.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipodigest.notifier.dto.ReportDto;
import com.ipodigest.notifier.service.AnalyticsService;
import com.ipodigest.notifier.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {
    
    private final AnalyticsService analyticsService;
    private final ObjectMapper objectMapper;
    
    @Override
    public ReportDto.CustomReport generateCustomReport(ReportDto.ReportRequest request) {
        Map<String, Object> data = new HashMap<>();
        List<ReportDto.ChartData> charts = new ArrayList<>();
        
        switch (request.getReportType()) {
            case "subscriber_analytics" -> {
                var stats = analyticsService.getSubscriberStats();
                data.put("subscriberStats", stats);
                
                charts.add(ReportDto.ChartData.builder()
                        .chartType("line")
                        .title("Subscriber Growth")
                        .labels(Arrays.asList("Jan", "Feb", "Mar", "Apr"))
                        .values(Arrays.asList(100, 150, 200, 250))
                        .build());
            }
            case "ipo_performance" -> {
                var performance = analyticsService.getIpoPerformance();
                data.put("ipoPerformance", performance);
                
                charts.add(ReportDto.ChartData.builder()
                        .chartType("bar")
                        .title("IPO Performance by Sector")
                        .labels(Arrays.asList("Tech", "Healthcare", "Finance"))
                        .values(Arrays.asList(15.5, 8.2, 12.1))
                        .build());
            }
            case "email_engagement" -> {
                var emailStats = analyticsService.getEmailStats();
                data.put("emailStats", emailStats);
                
                charts.add(ReportDto.ChartData.builder()
                        .chartType("pie")
                        .title("Email Engagement")
                        .labels(Arrays.asList("Opened", "Clicked", "Bounced"))
                        .values(Arrays.asList(65, 25, 10))
                        .build());
            }
        }
        
        return ReportDto.CustomReport.builder()
                .reportId(System.currentTimeMillis())
                .reportName(request.getReportType())
                .generatedAt(LocalDateTime.now())
                .data(data)
                .charts(charts)
                .metadata(ReportDto.ReportMetadata.builder()
                        .description("Custom report generated")
                        .periodStart(request.getFromDate())
                        .periodEnd(request.getToDate())
                        .totalRecords(100)
                        .generatedBy("System")
                        .build())
                .build();
    }
    
    @Override
    public byte[] exportReport(Long reportId, String format) {
        String sampleData = switch (format.toLowerCase()) {
            case "csv" -> "Date,Subscribers,IPOs,Emails\n2024-01-01,100,5,250\n2024-01-02,105,3,275";
            case "pdf" -> "PDF Report Content for Report ID: " + reportId;
            case "excel" -> "Excel Report Content for Report ID: " + reportId;
            default -> "Report data for ID: " + reportId;
        };
        
        return sampleData.getBytes();
    }
    
    @Override
    public ReportDto.ReportSummary getReportSummary(LocalDate fromDate, LocalDate toDate) {
        Map<String, Number> keyMetrics = new HashMap<>();
        keyMetrics.put("growthRate", 15.5);
        keyMetrics.put("engagementRate", 68.2);
        keyMetrics.put("conversionRate", 12.8);
        keyMetrics.put("churnRate", 3.2);
        
        return ReportDto.ReportSummary.builder()
                .totalSubscribers(1250L)
                .totalIpos(45L)
                .totalEmails(15000L)
                .keyMetrics(keyMetrics)
                .build();
    }
    
    @Override
    public String generateDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();
        
        dashboard.put("summary", Map.of(
                "totalUsers", 1250,
                "activeIpos", 8,
                "emailsSent", 15000,
                "systemHealth", "Good"
        ));
        
        dashboard.put("charts", Arrays.asList(
                Map.of("type", "line", "title", "User Growth", "data", Arrays.asList(100, 120, 150, 180)),
                Map.of("type", "bar", "title", "IPO Performance", "data", Arrays.asList(15, 22, 18, 25)),
                Map.of("type", "pie", "title", "Email Status", "data", Arrays.asList(85, 10, 5))
        ));
        
        dashboard.put("alerts", Arrays.asList(
                Map.of("type", "info", "message", "New IPO listing tomorrow"),
                Map.of("type", "warning", "message", "Email delivery rate below threshold")
        ));
        
        try {
            return objectMapper.writeValueAsString(dashboard);
        } catch (Exception e) {
            log.error("Error generating dashboard data", e);
            return "{}";
        }
    }
}