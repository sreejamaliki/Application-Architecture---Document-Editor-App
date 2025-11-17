package com.documenteditor.decorator;

public class BasicHTMLExporter implements Exporter {
    @Override
    public String export(String content) {
        return content;
    }

    @Override
    public String getDescription() {
        return "Basic HTML";
    }
}