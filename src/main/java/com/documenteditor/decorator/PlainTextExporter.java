package com.documenteditor.decorator;

public class PlainTextExporter implements Exporter {
    @Override
    public String export(String htmlContent) {
        String text = htmlContent
            .replaceAll("<[^>]*>", "")
            .replaceAll("&amp;", "&")
            .replaceAll("&lt;", "<")
            .replaceAll("&gt;", ">")
            .replaceAll("&quot;", "\"")
            .replaceAll("&#39;", "'")
            .replaceAll("\\s+", " ")
            .trim();
        
        return text;
    }

    @Override
    public String getDescription() {
        return "Plain Text";
    }
}