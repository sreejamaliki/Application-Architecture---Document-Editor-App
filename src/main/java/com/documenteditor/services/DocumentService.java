package com.documenteditor.services;

import com.documenteditor.model.Document;
import com.documenteditor.visitors.WordCountVisitor;
import com.documenteditor.visitors.HTMLExportVisitor;
import com.documenteditor.visitors.RenderVisitor;
import com.documenteditor.decorator.Exporter;
import com.documenteditor.singleton.Logger;

public class DocumentService {
    private Document currentDocument;
    private Logger logger;

    public DocumentService() {
        this.logger = Logger.getInstance();
    }

    public void createNewDocument(String title) {
        this.currentDocument = new Document(title);
        logger.log("Created new document: " + title);
    }

    public Document getCurrentDocument() {
        return currentDocument;
    }

    public void setCurrentDocument(Document document) {
        this.currentDocument = document;
        logger.log("Set current document to: " + document.getTitle());
    }

    public String renderDocument() {
        if (currentDocument == null) {
            return "No document loaded";
        }
        RenderVisitor renderer = new RenderVisitor();
        return currentDocument.accept(renderer);
    }

    public int getWordCount() {
        if (currentDocument == null) {
            return 0;
        }
        WordCountVisitor wordCounter = new WordCountVisitor();
        currentDocument.accept(wordCounter);
        return wordCounter.getWordCount();
    }

    public String exportToHTML() {
        if (currentDocument == null) {
            return "No document to export";
        }
        HTMLExportVisitor htmlExporter = new HTMLExportVisitor();
        return currentDocument.accept(htmlExporter);
    }

    public String exportWithFormat(Exporter exporter) {
        if (currentDocument == null) {
            return "No document to export";
        }
        HTMLExportVisitor htmlExporter = new HTMLExportVisitor();
        String htmlContent = currentDocument.accept(htmlExporter);
        return exporter.export(htmlContent);
    }

    public boolean hasDocument() {
        return currentDocument != null;
    }
}