package com.documenteditor.services;

import com.documenteditor.decorator.*;
import java.io.*;

public class ExportService {
    public void exportToFile(String content, String filename, String format) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(content);
            System.out.println("✅ Document exported successfully to: " + filename);
        } catch (IOException e) {
            throw new RuntimeException("Failed to export document: " + e.getMessage(), e);
        }
    }

    public Exporter getExporter(String format) {
        switch (format.toLowerCase()) {
            case "html":
                return new BasicHTMLExporter();
            case "html+css":
                return new CSSDecorator(new BasicHTMLExporter());
            case "markdown":
                return new MarkdownExporter();
            case "plain text":
                return new PlainTextExporter();
            default:
                return new BasicHTMLExporter();
        }
    }

    public String[] getAvailableFormats() {
        return new String[]{"HTML", "HTML+CSS", "Markdown", "Plain Text"};
    }
}