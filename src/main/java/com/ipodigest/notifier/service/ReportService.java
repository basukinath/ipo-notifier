package com.ipodigest.notifier.service;

import com.ipodigest.notifier.dto.ReportDto;

import java.time.LocalDate;

public interface ReportService {
    
    ReportDto.CustomReport generateCustomReport(ReportDto.ReportRequest request);
    
    byte[] exportReport(Long reportId, String format);
    
    ReportDto.ReportSummary getReportSummary(LocalDate fromDate, LocalDate toDate);
    
    String generateDashboardData();
}