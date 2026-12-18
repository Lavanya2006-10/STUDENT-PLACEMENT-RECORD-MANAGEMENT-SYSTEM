package com.placement.controller;

import com.placement.dto.AnalyticsDtos;
import com.placement.service.AuditLogService;
import com.placement.service.DashboardAnalyticsService;
import com.placement.service.ReportExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class DashboardAnalyticsController {

    private final DashboardAnalyticsService analyticsService;
    private final ReportExportService exportService;
    private final AuditLogService auditLogService;

    @GetMapping("/dashboard")
    public ResponseEntity<AnalyticsDtos.DashboardSummary> getDashboardSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/export/excel")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<byte[]> exportAnalyticsExcel() {
        AnalyticsDtos.DashboardSummary summary = analyticsService.getSummary();
        byte[] bytes = exportService.exportPlacementAnalyticsExcel(summary);
        auditLogService.log("EXPORT_PLACEMENT_REPORT_EXCEL", "ANALYTICS", null, "Exported placement report Excel");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=placement_analytics_report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    @GetMapping("/export/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<byte[]> exportAnalyticsPdf() {
        AnalyticsDtos.DashboardSummary summary = analyticsService.getSummary();
        byte[] bytes = exportService.exportPlacementAnalyticsPdf(summary);
        auditLogService.log("EXPORT_PLACEMENT_REPORT_PDF", "ANALYTICS", null, "Exported placement report PDF");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=placement_analytics_report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }
}
