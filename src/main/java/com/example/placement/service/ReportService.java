package com.example.placement.service;

import com.example.placement.entity.Application;
import com.example.placement.entity.Job;
import com.example.placement.entity.Student;
import com.example.placement.repository.ApplicationRepository;
import com.example.placement.repository.JobRepository;
import com.example.placement.repository.StudentRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {
    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;

    public ReportService(ApplicationRepository applicationRepository, StudentRepository studentRepository, JobRepository jobRepository) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
    }

    public byte[] generateExcelReport() throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Applications");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Application ID");
            header.createCell(1).setCellValue("Student");
            header.createCell(2).setCellValue("Job Title");
            header.createCell(3).setCellValue("Status");
            header.createCell(4).setCellValue("Applied At");
            List<Application> apps = applicationRepository.findAll();
            int rowIdx = 1;
            for (Application app : apps) {
                Row r = sheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(app.getId());
                r.createCell(1).setCellValue(app.getStudent().getName());
                r.createCell(2).setCellValue(app.getJob().getTitle());
                r.createCell(3).setCellValue(app.getStatus());
                r.createCell(4).setCellValue(app.getAppliedAt().toString());
            }
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] generatePdfReport() throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfDocument pdf = new PdfDocument(new PdfWriter(out));
            Document document = new Document(pdf);
            document.add(new Paragraph("Placement Report"));
            document.add(new Paragraph("Generated on: " + LocalDate.now()));

            Table table = new Table(5);
            table.addHeaderCell("Application ID");
            table.addHeaderCell("Student");
            table.addHeaderCell("Job Title");
            table.addHeaderCell("Status");
            table.addHeaderCell("Applied At");

            for (Application app : applicationRepository.findAll()) {
                table.addCell(String.valueOf(app.getId()));
                table.addCell(app.getStudent() != null ? app.getStudent().getName() : "");
                table.addCell(app.getJob() != null ? app.getJob().getTitle() : "");
                table.addCell(app.getStatus() != null ? app.getStatus() : "");
                table.addCell(app.getAppliedAt() != null ? app.getAppliedAt().toString() : "");
            }
            document.add(table);
            document.close();
            return out.toByteArray();
        }
    }
}
