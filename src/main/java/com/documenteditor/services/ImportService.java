package com.documenteditor.services;

import com.documenteditor.adapter.PersistenceAdapter;
import com.documenteditor.model.Document;
import com.documenteditor.singleton.Logger;

public class ImportService {
    private PersistenceAdapter persistenceAdapter;
    private Logger logger;

    public ImportService() {
        this.persistenceAdapter = new PersistenceAdapter();
        this.logger = Logger.getInstance();
    }

    public Document importDocument(String filename) {
        try {
            Document document = persistenceAdapter.loadDocument(filename);
            logger.log("Document imported from: " + filename);
            return document;
        } catch (Exception e) {
            logger.log("Failed to import document from: " + filename + " - " + e.getMessage());
            throw new RuntimeException("Import failed: " + e.getMessage(), e);
        }
    }

    public void exportDocument(Document document, String filename) {
        try {
            persistenceAdapter.saveDocument(document, filename);
            logger.log("Document exported to: " + filename);
        } catch (Exception e) {
            logger.log("Failed to export document to: " + filename + " - " + e.getMessage());
            throw new RuntimeException("Export failed: " + e.getMessage(), e);
        }
    }
}