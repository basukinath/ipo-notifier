package com.ipodigest.notifier.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ReportDto {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportRequest {
        private String reportType;
        private LocalDate fromDate;
        private LocalDate toDate;
        private List<String> metrics;
        private Map<String, Object> filters;
        private String groupBy;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomReport {
        private Long reportId;
        private String reportName;
        private LocalDateTime generatedAt;
        private Map<String, Object> data;
        private List<ChartData> charts;
        private ReportMetadata metadata;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartData {
        private String chartType;
        private String title;
        private List<String> labels;
        private List<Number> values;
        private Map<String, Object> options;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportMetadata {
        private String description;
        private LocalDate periodStart;
        private LocalDate periodEnd;
        private Integer totalRecords;
        private String generatedBy;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReportSummary {
        private Long totalSubscribers;
        private Long totalIpos;
        private Long totalEmails;
        private Map<String, Number> keyMetrics;
    }
}