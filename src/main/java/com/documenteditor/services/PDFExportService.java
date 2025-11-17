package com.documenteditor.services;

import com.documenteditor.model.Document;
import com.documenteditor.model.DocumentElement;
import com.documenteditor.model.Paragraph;
import com.documenteditor.model.Headline;
import com.documenteditor.model.Image;
import com.documenteditor.singleton.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * PDF Export Service - Working version without external dependencies
 */
public class PDFExportService {
    private Logger logger = Logger.getInstance();

    public PDFExportService() {
        logger.log("PDF Export Service initialized");
    }

    public void exportToPDF(Document document, String filename) {
        try {
            exportDocument(document, filename);
            logger.log("PDF exported successfully: " + filename);
        } catch (Exception e) {
            logger.logError("Failed to export PDF: " + filename, e);
            throw new RuntimeException("PDF export failed: " + e.getMessage(), e);
        }
    }

    private void exportDocument(Document document, String filename) throws IOException {
        StringBuilder pdfContent = new StringBuilder();
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        // PDF header
        pdfContent.append("==========================================\n");
        pdfContent.append("           DOCUMENT EXPORT - PDF\n");
        pdfContent.append("==========================================\n");
        pdfContent.append("Title: ").append(document.getTitle()).append("\n");
        pdfContent.append("Generated: ").append(timestamp).append("\n");
        pdfContent.append("Export Format: PDF (Text Simulation)\n");
        pdfContent.append("==========================================\n\n");
        
        // Document elements
        List<DocumentElement> elements = document.getElements();
        
        for (DocumentElement element : elements) {
            if (element instanceof Headline) {
                Headline headline = (Headline) element;
                String levelPrefix = "=".repeat(headline.getLevel());
                pdfContent.append(levelPrefix).append(" ").append(headline.getText()).append(" ").append(levelPrefix).append("\n\n");
            } else if (element instanceof Paragraph) {
                Paragraph paragraph = (Paragraph) element;
                pdfContent.append(paragraph.getText()).append("\n\n");
            } else if (element instanceof Image) {
                Image image = (Image) element;
                pdfContent.append("[Image: ").append(image.getFilename())
                         .append(" - ").append(image.getWidth()).append("x").append(image.getHeight()).append("]\n\n");
            }
        }
        
        // PDF footer
        pdfContent.append("==========================================\n");
        pdfContent.append("Total elements: ").append(elements.size()).append("\n");
        pdfContent.append("End of document\n");
        pdfContent.append("==========================================\n");
        
        // Write to file
        Files.write(Paths.get(filename), pdfContent.toString().getBytes());
    }
}