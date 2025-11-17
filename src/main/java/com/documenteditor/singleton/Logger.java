package com.documenteditor.singleton;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    private static Logger instance;
    private PrintWriter fileWriter;
    private boolean consoleOutput;
    private final DateTimeFormatter formatter;

    private Logger() {
        this.consoleOutput = true;
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        initializeFileWriter();
    }

    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }

    private void initializeFileWriter() {
        try {
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
            fileWriter = new PrintWriter(new FileWriter("logs/application.log", true));
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }

    public void log(String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        String logMessage = "[" + timestamp + "] " + message;

        if (consoleOutput) {
            System.out.println(logMessage);
        }

        if (fileWriter != null) {
            fileWriter.println(logMessage);
            fileWriter.flush();
        }
    }

    public void logError(String message, Exception e) {
        log("ERROR: " + message + " - " + e.getMessage());
        if (fileWriter != null) {
            e.printStackTrace(fileWriter);
            fileWriter.flush();
        }
    }

    public void setConsoleOutput(boolean enabled) {
        this.consoleOutput = enabled;
    }

    public void close() {
        if (fileWriter != null) {
            fileWriter.close();
        }
    }
}