package com.documenteditor;

import com.documenteditor.singleton.Logger;

public class Main {
    public static void main(String[] args) {
        Logger logger = Logger.getInstance();
        logger.log("Document Editor Application Started");
        
        try {
            CLI cli = new CLI();
            cli.start();
        } catch (Exception e) {
            logger.logError("Application error", e);
            System.err.println("An error occurred: " + e.getMessage());
        } finally {
            Logger.getInstance().close();
        }
    }
}