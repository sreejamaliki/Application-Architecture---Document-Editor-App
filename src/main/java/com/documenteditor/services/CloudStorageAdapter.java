package com.documenteditor.services;

import com.documenteditor.model.Document;
import com.documenteditor.singleton.Logger;

import java.util.List;

/**
 * Cloud Storage Adapter - Working version
 */
public class CloudStorageAdapter {
    private GoogleDriveService googleDriveService;
    private Logger logger;

    public CloudStorageAdapter() {
        this.googleDriveService = new GoogleDriveService();
        this.logger = Logger.getInstance();
    }

    public String saveToCloud(Document document, String filename) {
        try {
            // First save locally
            String localFilename = "temp_" + System.currentTimeMillis() + ".json";
            
            // Use PersistenceAdapter to save the document
            com.documenteditor.adapter.PersistenceAdapter persistenceAdapter = 
                new com.documenteditor.adapter.PersistenceAdapter();
            persistenceAdapter.saveDocument(document, localFilename);
            
            // Upload to Google Drive
            String fileId = googleDriveService.uploadFile(localFilename, "application/json");
            
            // Clean up local temp file
            java.io.File tempFile = new java.io.File(localFilename);
            if (tempFile.exists()) {
                tempFile.delete();
            }
            
            logger.log("Document saved to Google Drive: " + filename + " (ID: " + fileId + ")");
            return fileId;
        } catch (Exception e) {
            logger.logError("Failed to save document to cloud", e);
            throw new RuntimeException("Cloud save failed: " + e.getMessage(), e);
        }
    }

    public Document loadFromCloud(String fileId) {
        try {
            String tempFilename = "temp_download_" + System.currentTimeMillis() + ".json";
            googleDriveService.downloadFile(fileId, tempFilename);
            
            // Load document from downloaded file using PersistenceAdapter
            com.documenteditor.adapter.PersistenceAdapter persistenceAdapter = 
                new com.documenteditor.adapter.PersistenceAdapter();
            Document document = persistenceAdapter.loadDocument(tempFilename);
            
            // Clean up temp file
            java.io.File tempFile = new java.io.File(tempFilename);
            if (tempFile.exists()) {
                tempFile.delete();
            }
            
            logger.log("Document loaded from Google Drive: " + fileId);
            return document;
        } catch (Exception e) {
            logger.logError("Failed to load document from cloud", e);
            throw new RuntimeException("Cloud load failed: " + e.getMessage(), e);
        }
    }

    public List<GoogleDriveService.CloudFile> listCloudFiles() {
        try {
            return googleDriveService.listFiles();
        } catch (Exception e) {
            logger.logError("Failed to list cloud files", e);
            throw new RuntimeException("Cloud list failed: " + e.getMessage(), e);
        }
    }

    public boolean isCloudAvailable() {
        return googleDriveService != null && googleDriveService.isInitialized();
    }
}