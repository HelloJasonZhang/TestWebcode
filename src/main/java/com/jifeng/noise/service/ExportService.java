package com.jifeng.noise.service;

import com.jifeng.noise.model.NoiseEvent;
import com.jifeng.noise.repository.NoiseEventRepository;
import com.jifeng.noise.util.MaskUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ExportService {

    @Autowired
    private NoiseEventRepository eventRepository;

    public byte[] exportEventsToExcel() throws IOException {
        List<NoiseEvent> events = eventRepository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("噪声事件");

        // Create header style
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // Header
        Row headerRow = sheet.createRow(0);
        String[] headers = {
            "案件编号", "地址", "门牌号", "噪声类型", "发生时段", 
            "影响范围", "分贝值", "状态", "举报人", "举报人电话",
            "处理人", "创建时间", "更新时间", "截止时间"
        };
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Data
        int rowNum = 1;
        for (NoiseEvent event : events) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(event.getCaseNumber());
            row.createCell(1).setCellValue(event.getAddress());
            row.createCell(2).setCellValue(event.getHouseNumber());
            row.createCell(3).setCellValue(event.getNoiseType());
            row.createCell(4).setCellValue(event.getOccurrenceTime());
            row.createCell(5).setCellValue(event.getImpactScope());
            row.createCell(6).setCellValue(event.getManualDecibel() != null ? event.getManualDecibel() : 0);
            row.createCell(7).setCellValue(getStatusText(event.getStatus()));
            row.createCell(8).setCellValue(event.getReporter() != null ? MaskUtil.maskName(event.getReporter().getName()) : "");
            row.createCell(9).setCellValue(event.getReporter() != null ? MaskUtil.maskPhone(event.getReporter().getPhone()) : "");
            row.createCell(10).setCellValue(event.getAssignee() != null ? event.getAssignee().getName() : "");
            row.createCell(11).setCellValue(event.getCreatedAt() != null ? event.getCreatedAt().toString() : "");
            row.createCell(12).setCellValue(event.getUpdatedAt() != null ? event.getUpdatedAt().toString() : "");
            row.createCell(13).setCellValue(event.getDeadline() != null ? event.getDeadline().toString() : "");
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }
    
    private String getStatusText(String status) {
        if (status == null) return "";
        switch (status) {
            case "ACCEPTANCE": return "受理中";
            case "DISPATCH": return "已派单";
            case "PENDING_ARRIVAL": return "待到场";
            case "PROCESSING": return "处理中";
            case "RECTIFICATION": return "整改中";
            case "REVIEW": return "审核中";
            case "URGENT_ESCALATED": return "紧急升级";
            case "CLOSED": return "已关闭";
            default: return status;
        }
    }
}
