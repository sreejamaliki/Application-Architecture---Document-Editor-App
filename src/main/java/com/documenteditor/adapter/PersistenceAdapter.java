package com.documenteditor.adapter;

import com.documenteditor.model.Document;
import java.io.*;
import com.documenteditor.singleton.Logger;

public class PersistenceAdapter {
    private DocumentAdapter documentAdapter;
    private Logger logger;

    public PersistenceAdapter() {
        this.documentAdapter = new DocumentAdapter();
        this.logger = Logger.getInstance();
    }

    public void saveDocument(Document document, String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            String serializedData = documentAdapter.serializeDocument(document);
            writer.write(serializedData);
            logger.log("Document saved to: " + filename);
        } catch (IOException e) {
            logger.log("Error saving document: " + e.getMessage());
            throw new RuntimeException("Failed to save document", e);
        }
    }

    public Document loadDocument(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
            Document document = documentAdapter.deserializeDocument(content.toString());
            logger.log("Document loaded from: " + filename);
            return document;
        } catch (IOException e) {
            logger.log("Error loading document: " + e.getMessage());
            throw new RuntimeException("Failed to load document", e);
        }
    }
}