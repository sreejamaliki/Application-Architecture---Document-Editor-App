package com.documenteditor;

import com.documenteditor.singleton.Logger;

/**
 * Main application entry point with proper lifecycle management
 */
public class Application {
    private CLI cli;
    private Logger logger;

    public Application() {
        this.logger = Logger.getInstance();
        this.cli = new CLI();
        logger.log("Application initialized successfully");
    }

    /**
     * Start the application
     */
    public void start() {
        logger.log("Application starting...");
        System.out.println("==========================================");
        System.out.println("    DOCUMENT EDITOR APPLICATION");
        System.out.println("==========================================");
        System.out.println("Version: 2.0");
        System.out.println("Architecture: Multi-pattern Design");
        System.out.println("Features: PDF Export + Google Drive");
        System.out.println("==========================================");
        
        cli.start();
    }

    /**
     * Gracefully shutdown the application
     */
    public void shutdown() {
        logger.log("Application shutting down...");
        Logger.getInstance().close();
        System.out.println("Application shutdown completed.");
    }

    /**
     * Main method for Application class entry point
     */
    public static void main(String[] args) {
        Application app = new Application();
        
        // Add shutdown hook for graceful shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            app.shutdown();
        }));

        try {
            app.start();
        } catch (Exception e) {
            Logger.getInstance().logError("Fatal application error", e);
            System.err.println("Fatal error: " + e.getMessage());
        } finally {
            app.shutdown();
        }
    }
}