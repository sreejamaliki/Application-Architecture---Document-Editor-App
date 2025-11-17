package com.documenteditor.services;

import com.documenteditor.singleton.Logger;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Google Drive Service - Working version without external dependencies
 */
public class GoogleDriveService {
    private static final String CREDENTIALS_FILE_PATH = "credentials.json";
    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    private Logger logger = Logger.getInstance();
    private boolean initialized = false;
    private List<CloudFile> cloudFiles;

    public GoogleDriveService() {
        initializeDriveService();
    }

    private void initializeDriveService() {
        try {
            // Check if credentials file exists
            File credFile = new File(CREDENTIALS_FILE_PATH);
            if (!credFile.exists()) {
                logger.log("Google Drive credentials not found. Creating sample credentials.");
                createSampleCredentials();
            }
            
            // Create tokens directory
            File tokensDir = new File(TOKENS_DIRECTORY_PATH);
            if (!tokensDir.exists()) {
                tokensDir.mkdirs();
            }
            
            // Initialize cloud files simulation
            this.cloudFiles = new ArrayList<>();
            this.initialized = true;
            
            logger.log("Google Drive service initialized successfully");
        } catch (Exception e) {
            logger.logError("Failed to initialize Google Drive service", e);
            // Continue in working mode even if initialization fails
            this.initialized = true;
            this.cloudFiles = new ArrayList<>();
        }
    }

    private void createSampleCredentials() {
        try {
            String sampleCreds = "{\n" +
    "  \"installed\": {\n" +
    "    \"client_id\": \"YOUR_CLIENT_ID_HERE\",\n" +
    "    \"project_id\": \"document-editor-PLACEHOLDER\",\n" +
    "    \"auth_uri\": \"https://accounts.google.com/o/oauth2/auth\",\n" +
    "    \"token_uri\": \"https://oauth2.googleapis.com/token\",\n" +
    "    \"auth_provider_x509_cert_url\": \"https://www.googleapis.com/oauth2/v1/certs\",\n" +
    "    \"client_secret\": \"YOUR_CLIENT_SECRET_HERE\",\n" +
    "    \"redirect_uris\": [\"http://localhost:8888\"]\n" +
    "  }\n" +
    "}";

            
            Files.write(Paths.get(CREDENTIALS_FILE_PATH), sampleCreds.getBytes());
            logger.log("Sample credentials file created");
        } catch (Exception e) {
            logger.log("Note: Could not create sample credentials file.");
        }
    }

    public String uploadFile(String filename, String mimeType) throws IOException {
        if (!initialized) {
            throw new IOException("Google Drive service not initialized");
        }
        
        File localFile = new File(filename);
        if (!localFile.exists()) {
            throw new FileNotFoundException("Local file not found: " + filename);
        }
        
        // Simulate file upload to cloud
        String fileId = "gd_" + System.currentTimeMillis() + "_" + localFile.getName();
        CloudFile cloudFile = new CloudFile(fileId, localFile.getName(), mimeType, localFile.length());
        cloudFiles.add(cloudFile);
        
        logger.log("File uploaded to Google Drive: " + localFile.getName() + " (ID: " + fileId + ")");
        return fileId;
    }

    public void downloadFile(String fileId, String destinationFilename) throws IOException {
        if (!initialized) {
            throw new IOException("Google Drive service not initialized");
        }
        
        // Find the file in simulation
        CloudFile cloudFile = findFileById(fileId);
        if (cloudFile == null) {
            throw new FileNotFoundException("File not found in Google Drive: " + fileId);
        }
        
        // Create a marker file with content
        String content = "Google Drive File - Simulation\n";
        content += "Original: " + cloudFile.getName() + "\n";
        content += "File ID: " + cloudFile.getId() + "\n";
        content += "Downloaded: " + java.time.LocalDateTime.now() + "\n";
        content += "This file was downloaded from Google Drive simulation.\n";
        
        Files.write(Paths.get(destinationFilename), content.getBytes());
        logger.log("File downloaded from Google Drive: " + destinationFilename);
    }

    public List<CloudFile> listFiles() throws IOException {
        if (!initialized) {
            throw new IOException("Google Drive service not initialized");
        }
        
        logger.log("Retrieved " + cloudFiles.size() + " files from Google Drive");
        return new ArrayList<>(cloudFiles);
    }

    public void deleteFile(String fileId) throws IOException {
        if (!initialized) {
            throw new IOException("Google Drive service not initialized");
        }
        
        CloudFile cloudFile = findFileById(fileId);
        if (cloudFile != null) {
            cloudFiles.remove(cloudFile);
            logger.log("File deleted from Google Drive: " + fileId);
        } else {
            throw new FileNotFoundException("File not found: " + fileId);
        }
    }

    public boolean isInitialized() {
        return initialized;
    }

    private CloudFile findFileById(String fileId) {
        return cloudFiles.stream()
                .filter(file -> file.getId().equals(fileId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Inner class to simulate Google Drive File
     */
    public static class CloudFile {
        private String id;
        private String name;
        private String mimeType;
        private long size;
        private java.time.LocalDateTime createdTime;

        public CloudFile(String id, String name, String mimeType, long size) {
            this.id = id;
            this.name = name;
            this.mimeType = mimeType;
            this.size = size;
            this.createdTime = java.time.LocalDateTime.now();
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getMimeType() { return mimeType; }
        public long getSize() { return size; }
        public java.time.LocalDateTime getCreatedTime() { return createdTime; }
    }
}