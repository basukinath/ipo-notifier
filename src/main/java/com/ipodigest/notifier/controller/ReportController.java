package com.ipodigest.notifier.controller;

import com.ipodigest.notifier.dto.ReportDto;
import com.ipodigest.notifier.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportController {
    
    private final ReportService reportService;
    
    @PostMapping("/custom")
    public ResponseEntity<ReportDto.CustomReport> generateCustomReport(
            @RequestBody ReportDto.ReportRequest request) {
        return ResponseEntity.ok(reportService.generateCustomReport(request));
    }
    
    @GetMapping("/{reportId}/export")
    public ResponseEntity<byte[]> exportReport(
            @PathVariable Long reportId,
            @RequestParam(defaultValue = "csv") String format) {
        
        byte[] reportData = reportService.exportReport(reportId, format);
        
        String filename = "report_" + reportId + "." + format;
        MediaType mediaType = switch (format.toLowerCase()) {
            case "pdf" -> MediaType.APPLICATION_PDF;
            case "excel" -> MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            default -> MediaType.parseMediaType("text/csv");
        };
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(mediaType)
                .body(reportData);
    }
    
    @GetMapping("/summary")
    public ResponseEntity<ReportDto.ReportSummary> getReportSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(reportService.getReportSummary(fromDate, toDate));
    }
    
    @GetMapping("/dashboard")
    public ResponseEntity<String> getDashboardData() {
        return ResponseEntity.ok(reportService.generateDashboardData());
    }
}