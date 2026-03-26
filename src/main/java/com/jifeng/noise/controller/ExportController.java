package com.jifeng.noise.controller;

import com.jifeng.noise.model.User;
import com.jifeng.noise.service.AuditService;
import com.jifeng.noise.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/export")
@PreAuthorize("hasPermission(null, 'PAGE_EXPORT')")
public class ExportController {

    @Autowired
    private ExportService exportService;
    
    @Autowired
    private AuditService auditService;

    @GetMapping("/events/excel")
    public ResponseEntity<byte[]> exportEventsToExcel(@AuthenticationPrincipal User user) throws IOException {
        byte[] data = exportService.exportEventsToExcel();
        
        // Audit log
        auditService.log(user.getEmail(), "EXPORT", "NoiseEvent", null, 
            "导出噪声事件数据到 Excel");
        
        String filename = "noise_events_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
        
        // Use URLEncoder to encode filename for Content-Disposition header
        String encodedFilename = java.net.URLEncoder.encode(filename, "UTF-8").replaceAll("\\+", "%20");
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFilename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}
