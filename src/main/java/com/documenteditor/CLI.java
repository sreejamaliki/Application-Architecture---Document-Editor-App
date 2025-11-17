package com.documenteditor;

import com.documenteditor.services.*;
import com.documenteditor.commands.*;
import com.documenteditor.factories.*;
import com.documenteditor.model.*;
import com.documenteditor.observer.UIObserver;
import com.documenteditor.singleton.Logger;

import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CLI {
    private Scanner scanner;
    private DocumentService documentService;
    private ExportService exportService;
    private ImportService importService;
    private DocumentElementFactory elementFactory;
    private Invoker commandInvoker;
    private Logger logger;
    private boolean running;
    
    // New services for PDF and Google Drive
    private PDFExportService pdfExportService;
    private CloudStorageAdapter cloudStorageAdapter;

    // ANSI color codes for professional UI
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BOLD = "\u001B[1m";
    public static final String UNDERLINE = "\u001B[4m";

    public CLI() {
        this.scanner = new Scanner(System.in);
        this.documentService = new DocumentService();
        this.exportService = new ExportService();
        this.importService = new ImportService();
        this.elementFactory = new ConcreteDocumentElementFactory();
        this.commandInvoker = new Invoker();
        this.logger = Logger.getInstance();
        this.running = true;
        
        // Initialize new services
        this.pdfExportService = new PDFExportService();
        this.cloudStorageAdapter = new CloudStorageAdapter();
        
        logger.log("CLI initialized successfully with PDF and Google Drive support");
    }

    public void start() {
        displayWelcomeMessage();
        
        while (running) {
            try {
                showMainMenu();
                String choice = scanner.nextLine().trim();
                handleMainMenuChoice(choice);
            } catch (Exception e) {
                logger.logError("Unexpected error in main menu", e);
                printError("An unexpected error occurred. Please try again.");
            }
        }
    }

    private void displayWelcomeMessage() {
        clearScreen();
        printHeader("DOCUMENT EDITOR APPLICATION v1.0");
        System.out.println(CYAN + "A modern document editor with PDF export and Google Drive integration");
        System.out.println("Built with multiple design patterns for extensibility");
        printSeparator();
        System.out.println(YELLOW + "Features: " + WHITE + "PDF Export, Google Drive Cloud Storage" + RESET);
        System.out.println(YELLOW + "Tip: Use descriptive names for your documents and files");
        System.out.println("     Examples: " + WHITE + "memo.json, report.pdf, project.html" + RESET);
        pause(2);
    }

    private void showMainMenu() {
        clearScreen();
        printHeader("MAIN MENU");
        
        String docStatus = documentService.hasDocument() ? 
            GREEN + documentService.getCurrentDocument().getTitle() + 
            (documentService.getCurrentDocument().isModified() ? YELLOW + " [MODIFIED]" : "") : 
            RED + "No document loaded";
        
        System.out.println("Current Document: " + docStatus + RESET);
        System.out.println("Cloud Status: " + (cloudStorageAdapter.isCloudAvailable() ? 
            GREEN + "Google Drive Connected" : YELLOW + "Available after authentication") + RESET);
        System.out.println("PDF Export: " + GREEN + "Available" + RESET);
        System.out.println();
        
        String[] menuItems = {
            "1. Create New Document",
            "2. Document Operations",
            "3. Undo/Redo Operations",
            "4. Import/Export Operations", 
            "5. PDF Export Operations",
            "6. Cloud Storage Operations",
            "7. System Information",
            "0. Exit Application"
        };
        
        for (String item : menuItems) {
            System.out.println("   " + item);
        }
        
        printSeparator();
        System.out.print(BLUE + "Choose an option (0-7): " + RESET);
    }

    private void handleMainMenuChoice(String choice) {
        switch (choice) {
            case "1":
                createNewDocument();
                break;
            case "2":
                if (checkDocumentExists()) {
                    documentOperations();
                }
                break;
            case "3":
                undoRedoOperations();
                break;
            case "4":
                importExportOperations();
                break;
            case "5":
                if (checkDocumentExists()) {
                    pdfExportOperations();
                }
                break;
            case "6":
                cloudStorageOperations();
                break;
            case "7":
                showSystemInformation();
                break;
            case "0":
                exitApplication();
                break;
            default:
                printError("Invalid choice. Please enter a number between 0 and 7.");
                pause(2);
        }
    }

    private boolean checkDocumentExists() {
        if (!documentService.hasDocument()) {
            printWarning("No document loaded. Please create a document first.");
            System.out.print("Press Enter to continue...");
            scanner.nextLine();
            return false;
        }
        return true;
    }

    private void createNewDocument() {
        clearScreen();
        printHeader("CREATE NEW DOCUMENT");
        
        System.out.println(YELLOW + "Examples: " + WHITE + "Weekly Report, Project Proposal, Meeting Notes" + RESET);
        System.out.print(CYAN + "Enter document title: " + RESET);
        String title = scanner.nextLine().trim();
        
        if (!title.isEmpty()) {
            documentService.createNewDocument(title);
            
            // Register observer for the new document
            UIObserver uiObserver = new UIObserver();
            documentService.getCurrentDocument().registerObserver(uiObserver);
            
            printSuccess("Document '" + title + "' created successfully!");
            logger.log("New document created: " + title);
            pause(2);
        } else {
            printError("Document title cannot be empty.");
            pause(2);
        }
    }

    // =========================================================================
    // DOCUMENT OPERATIONS
    // =========================================================================

    private void documentOperations() {
        while (true) {
            clearScreen();
            printHeader("DOCUMENT OPERATIONS");
            
            Document doc = documentService.getCurrentDocument();
            System.out.println("Document: " + GREEN + doc.getTitle() + RESET);
            System.out.println("Statistics: " + CYAN + doc.getElements().size() + " elements" + 
                             " | " + doc.getElements().stream().filter(e -> e instanceof Paragraph).count() + " paragraphs" +
                             " | " + doc.getElements().stream().filter(e -> e instanceof Headline).count() + " headlines" +
                             " | " + doc.getElements().stream().filter(e -> e instanceof Image).count() + " images" + RESET);
            System.out.println("Word Count: " + YELLOW + documentService.getWordCount() + RESET + 
                             " | Status: " + (doc.isModified() ? YELLOW + "MODIFIED" : GREEN + "SAVED") + RESET);
            System.out.println();
            
            String[] menuItems = {
                "1. Add Paragraph",
                "2. Add Headline", 
                "3. Add Image",
                "4. Render Document to Console",
                "5. Show Word Count",
                "6. Export with Format",
                "7. Show Document Statistics",
                "0. Back to Main Menu"
            };
            
            for (String item : menuItems) {
                System.out.println("   " + item);
            }
            
            printSeparator();
            System.out.print(BLUE + "Choose an option (0-7): " + RESET);

            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addParagraph();
                    break;
                case "2":
                    addHeadline();
                    break;
                case "3":
                    addImage();
                    break;
                case "4":
                    renderDocument();
                    pause(3);
                    break;
                case "5":
                    showWordCount();
                    pause(2);
                    break;
                case "6":
                    exportWithFormat();
                    break;
                case "7":
                    showDocumentStatistics();
                    pause(3);
                    break;
                case "0":
                    return;
                default:
                    printError("Invalid choice. Please enter a number between 0 and 7.");
                    pause(2);
            }
        }
    }

    private void addParagraph() {
        System.out.print(CYAN + "Enter paragraph text: " + RESET);
        String text = scanner.nextLine().trim();
        
        if (!text.isEmpty()) {
            try {
                DocumentElement paragraph = elementFactory.createParagraph(text);
                Command command = new AddElementCommand(documentService.getCurrentDocument(), paragraph);
                commandInvoker.executeCommand(command);
                printSuccess("Paragraph added successfully!");
                pause(1);
            } catch (Exception e) {
                logger.logError("Error adding paragraph", e);
                printError("Error adding paragraph: " + e.getMessage());
                pause(2);
            }
        } else {
            printError("Paragraph text cannot be empty.");
            pause(2);
        }
    }

    private void addHeadline() {
        System.out.print(CYAN + "Enter headline text: " + RESET);
        String text = scanner.nextLine().trim();
        
        if (!text.isEmpty()) {
            System.out.print(CYAN + "Enter headline level (1-3): " + RESET);
            try {
                int level = Integer.parseInt(scanner.nextLine().trim());
                if (level >= 1 && level <= 3) {
                    DocumentElement headline = elementFactory.createHeadline(text, level);
                    Command command = new AddElementCommand(documentService.getCurrentDocument(), headline);
                    commandInvoker.executeCommand(command);
                    printSuccess("Headline (H" + level + ") added successfully!");
                    pause(1);
                } else {
                    printError("Headline level must be between 1 and 3.");
                    pause(2);
                }
            } catch (NumberFormatException e) {
                printError("Invalid level. Please enter a number between 1 and 3.");
                pause(2);
            } catch (Exception e) {
                logger.logError("Error adding headline", e);
                printError("Error adding headline: " + e.getMessage());
                pause(2);
            }
        } else {
            printError("Headline text cannot be empty.");
            pause(2);
        }
    }

    private void addImage() {
        System.out.println(YELLOW + "Examples: " + WHITE + "photo.jpg, diagram.png, chart.svg" + RESET);
        System.out.print(CYAN + "Enter image filename: " + RESET);
        String filename = scanner.nextLine().trim();
        
        if (!filename.isEmpty()) {
            try {
                System.out.print(CYAN + "Enter image width: " + RESET);
                int width = Integer.parseInt(scanner.nextLine().trim());
                System.out.print(CYAN + "Enter image height: " + RESET);
                int height = Integer.parseInt(scanner.nextLine().trim());
                
                if (width > 0 && height > 0) {
                    DocumentElement image = elementFactory.createImage(filename, width, height);
                    Command command = new AddElementCommand(documentService.getCurrentDocument(), image);
                    commandInvoker.executeCommand(command);
                    printSuccess("Image '" + filename + "' (" + width + "x" + height + ") added successfully!");
                    pause(1);
                } else {
                    printError("Image dimensions must be positive numbers.");
                    pause(2);
                }
            } catch (NumberFormatException e) {
                printError("Invalid dimensions. Please enter numbers for width and height.");
                pause(2);
            } catch (Exception e) {
                logger.logError("Error adding image", e);
                printError("Error adding image: " + e.getMessage());
                pause(2);
            }
        } else {
            printError("Image filename cannot be empty.");
            pause(2);
        }
    }

    private void renderDocument() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("DOCUMENT RENDER: " + documentService.getCurrentDocument().getTitle());
        System.out.println("=".repeat(80));
        System.out.println(documentService.renderDocument());
    }

    private void showWordCount() {
        int wordCount = documentService.getWordCount();
        System.out.println("\n" + GREEN + "WORD COUNT: " + YELLOW + wordCount + " words" + RESET);
    }

    private void exportWithFormat() {
        clearScreen();
        printHeader("EXPORT OPTIONS");
        
        String[] formats = exportService.getAvailableFormats();
        System.out.println(YELLOW + "Choose export format based on your needs:" + RESET);
        System.out.println(WHITE + "   HTML - For web browsers" + RESET);
        System.out.println(WHITE + "   HTML+CSS - Styled web page" + RESET); 
        System.out.println(WHITE + "   Markdown - For documentation" + RESET);
        System.out.println(WHITE + "   Plain Text - Simple text file" + RESET);
        System.out.println();
        
        for (int i = 0; i < formats.length; i++) {
            System.out.println("   " + (i + 1) + ". " + formats[i]);
        }
        System.out.println("   0. Back to Document Operations");
        
        printSeparator();
        System.out.print(BLUE + "Choose export format: " + RESET);
        
        try {
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                return;
            }
            
            int formatChoice = Integer.parseInt(input);
            if (formatChoice >= 1 && formatChoice <= formats.length) {
                String format = formats[formatChoice - 1];
                var exporter = exportService.getExporter(format);
                String content = documentService.exportWithFormat(exporter);
                
                System.out.println(YELLOW + "Filename examples: " + WHITE + 
                    "memo." + getFileExtension(format) + ", report." + getFileExtension(format) + 
                    ", document." + getFileExtension(format) + RESET);
                System.out.print(CYAN + "Enter filename to export (or '0' to go back): " + RESET);
                String filename = scanner.nextLine().trim();
                
                if (filename.equals("0")) {
                    return;
                }
                
                if (!filename.isEmpty()) {
                    // Add extension if not provided
                    if (!filename.contains(".")) {
                        filename += "." + getFileExtension(format);
                    }
                    
                    exportService.exportToFile(content, filename, format);
                    documentService.getCurrentDocument().clearModified();
                    printSuccess("Document exported successfully to: " + filename);
                    pause(2);
                } else {
                    printError("Filename cannot be empty.");
                    pause(2);
                }
            } else {
                printError("Invalid format choice. Please select from 0 to " + formats.length);
                pause(2);
            }
        } catch (NumberFormatException e) {
            printError("Please enter a valid number.");
            pause(2);
        } catch (Exception e) {
            logger.logError("Error during export", e);
            printError("Error during export: " + e.getMessage());
            pause(2);
        }
    }

    private String getFileExtension(String format) {
        switch (format.toLowerCase()) {
            case "html":
            case "html+css":
                return "html";
            case "markdown":
                return "md";
            case "plain text":
                return "txt";
            default:
                return "txt";
        }
    }

    private void showDocumentStatistics() {
        Document doc = documentService.getCurrentDocument();
        long paragraphCount = doc.getElements().stream().filter(e -> e instanceof Paragraph).count();
        long headlineCount = doc.getElements().stream().filter(e -> e instanceof Headline).count();
        long imageCount = doc.getElements().stream().filter(e -> e instanceof Image).count();
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("DOCUMENT STATISTICS");
        System.out.println("=".repeat(60));
        System.out.println("Title: " + GREEN + doc.getTitle() + RESET);
        System.out.println("Total Elements: " + CYAN + doc.getElements().size() + RESET);
        System.out.println("Paragraphs: " + CYAN + paragraphCount + RESET);
        System.out.println("Headlines: " + CYAN + headlineCount + RESET);
        System.out.println("Images: " + CYAN + imageCount + RESET);
        System.out.println("Word Count: " + YELLOW + documentService.getWordCount() + RESET);
        System.out.println("Status: " + (doc.isModified() ? YELLOW + "MODIFIED (Unsaved changes)" : GREEN + "SAVED") + RESET);
        System.out.println("Undoable Actions: " + (commandInvoker.canUndo() ? GREEN + commandInvoker.getHistory().getUndoSize() + " available" : RED + "None") + RESET);
        System.out.println("Redoable Actions: " + (commandInvoker.canRedo() ? GREEN + commandInvoker.getHistory().getRedoSize() + " available" : RED + "None") + RESET);
        System.out.println("=".repeat(60));
    }

    // =========================================================================
    // UNDO/REDO OPERATIONS
    // =========================================================================

    private void undoRedoOperations() {
        while (true) {
            clearScreen();
            printHeader("UNDO/REDO OPERATIONS");
            
            System.out.println("Undo: " + (commandInvoker.canUndo() ? GREEN + "Available (" + commandInvoker.getHistory().getUndoSize() + " actions)" : RED + "No actions to undo") + RESET);
            System.out.println("Redo: " + (commandInvoker.canRedo() ? GREEN + "Available (" + commandInvoker.getHistory().getRedoSize() + " actions)" : RED + "No actions to redo") + RESET);
            System.out.println();
            
            String[] menuItems = {
                "1. Undo Last Action",
                "2. Redo Last Action", 
                "3. Show Command History",
                "0. Back to Main Menu"
            };
            
            for (String item : menuItems) {
                System.out.println("   " + item);
            }
            
            printSeparator();
            System.out.print(BLUE + "Choose an option (0-3): " + RESET);

            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    undoLastAction();
                    pause(1);
                    break;
                case "2":
                    redoLastAction();
                    pause(1);
                    break;
                case "3":
                    showCommandHistory();
                    pause(2);
                    break;
                case "0":
                    return;
                default:
                    printError("Invalid choice. Please enter a number between 0 and 3.");
                    pause(2);
            }
        }
    }

    private void undoLastAction() {
        if (commandInvoker.canUndo()) {
            commandInvoker.undo();
            printSuccess("Last action undone successfully.");
        } else {
            printWarning("Nothing to undo.");
        }
    }

    private void redoLastAction() {
        if (commandInvoker.canRedo()) {
            commandInvoker.redo();
            printSuccess("Last action redone successfully.");
        } else {
            printWarning("Nothing to redo.");
        }
    }

    private void showCommandHistory() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("COMMAND HISTORY");
        System.out.println("=".repeat(50));
        System.out.println("Undo Stack: " + commandInvoker.getHistory().getUndoSize() + " actions");
        System.out.println("Redo Stack: " + commandInvoker.getHistory().getRedoSize() + " actions");
        System.out.println("Check " + YELLOW + "logs/application.log" + RESET + " for detailed history");
        System.out.println("=".repeat(50));
    }

    // =========================================================================
    // IMPORT/EXPORT OPERATIONS
    // =========================================================================

    private void importExportOperations() {
        while (true) {
            clearScreen();
            printHeader("IMPORT/EXPORT OPERATIONS");
            
            String[] menuItems = {
                "1. Import Document from File",
                "2. Export Document to File", 
                "0. Back to Main Menu"
            };
            
            for (String item : menuItems) {
                System.out.println("   " + item);
            }
            
            printSeparator();
            System.out.print(BLUE + "Choose an option (0-2): " + RESET);

            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    importDocument();
                    break;
                case "2":
                    if (checkDocumentExists()) {
                        exportDocumentToFile();
                    }
                    break;
                case "0":
                    return;
                default:
                    printError("Invalid choice. Please enter a number between 0 and 2.");
                    pause(2);
            }
        }
    }

    private void importDocument() {
        System.out.println(YELLOW + "Supported formats: JSON files (e.g., memo.json, document.json)" + RESET);
        System.out.print(CYAN + "Enter filename to import (or '0' to go back): " + RESET);
        String filename = scanner.nextLine().trim();
        
        if (filename.equals("0")) {
            return;
        }
        
        if (!filename.isEmpty()) {
            try {
                // Add .json extension if not provided
                if (!filename.contains(".")) {
                    filename += ".json";
                }
                
                Document document = importService.importDocument(filename);
                documentService.setCurrentDocument(document);
                
                // Register observer for the imported document
                UIObserver uiObserver = new UIObserver();
                document.registerObserver(uiObserver);
                
                printSuccess("Document imported successfully!");
                System.out.println("Loaded: " + GREEN + document.getTitle() + RESET + 
                    " with " + CYAN + document.getElements().size() + " elements" + RESET);
                pause(3);
            } catch (Exception e) {
                logger.logError("Failed to import document: " + filename, e);
                printError("Failed to import document: " + e.getMessage());
                System.out.println(YELLOW + "Make sure the file exists and is a valid document file." + RESET);
                pause(3);
            }
        } else {
            printError("Filename cannot be empty.");
            pause(2);
        }
    }

    private void exportDocumentToFile() {
        System.out.println(YELLOW + "The document will be saved as JSON format" + RESET);
        System.out.println(YELLOW + "Examples: " + WHITE + "memo.json, report.json, backup.json" + RESET);
        System.out.print(CYAN + "Enter filename to export (or '0' to go back): " + RESET);
        String filename = scanner.nextLine().trim();
        
        if (filename.equals("0")) {
            return;
        }
        
        if (!filename.isEmpty()) {
            try {
                // Add .json extension if not provided
                if (!filename.contains(".")) {
                    filename += ".json";
                }
                
                importService.exportDocument(documentService.getCurrentDocument(), filename);
                documentService.getCurrentDocument().clearModified();
                printSuccess("Document exported successfully to: " + filename);
                pause(2);
            } catch (Exception e) {
                logger.logError("Failed to export document: " + filename, e);
                printError("Failed to export document: " + e.getMessage());
                pause(2);
            }
        } else {
            printError("Filename cannot be empty.");
            pause(2);
        }
    }

    // =========================================================================
    // PDF EXPORT OPERATIONS
    // =========================================================================

    private void pdfExportOperations() {
        while (true) {
            clearScreen();
            printHeader("PDF EXPORT OPERATIONS");
            
            System.out.println("Current Document: " + GREEN + documentService.getCurrentDocument().getTitle() + RESET);
            System.out.println("PDF Export Service: " + GREEN + "Available" + RESET);
            System.out.println();
            
            String[] menuItems = {
                "1. Export Document to PDF",
                "2. Export to PDF and Save Locally",
                "0. Back to Main Menu"
            };
            
            for (String item : menuItems) {
                System.out.println("   " + item);
            }
            
            printSeparator();
            System.out.print(BLUE + "Choose an option (0-2): " + RESET);

            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    exportToPDF();
                    break;
                case "2":
                    exportToPDFAndSave();
                    break;
                case "0":
                    return;
                default:
                    printError("Invalid choice. Please enter a number between 0 and 2.");
                    pause(2);
            }
        }
    }

    private void exportToPDF() {
        try {
            System.out.println(YELLOW + "Examples: " + WHITE + "report.pdf, document.pdf, output.pdf" + RESET);
            System.out.print(CYAN + "Enter PDF filename: " + RESET);
            String filename = scanner.nextLine().trim();
            
            if (filename.isEmpty()) {
                filename = documentService.getCurrentDocument().getTitle() + ".pdf";
            }
            
            if (!filename.toLowerCase().endsWith(".pdf")) {
                filename += ".pdf";
            }
            
            pdfExportService.exportToPDF(documentService.getCurrentDocument(), filename);
            printSuccess("PDF exported successfully: " + filename);
            pause(2);
        } catch (Exception e) {
            printError("Failed to export PDF: " + e.getMessage());
            pause(2);
        }
    }

    private void exportToPDFAndSave() {
        try {
            String pdfFilename = documentService.getCurrentDocument().getTitle() + ".pdf";
            pdfExportService.exportToPDF(documentService.getCurrentDocument(), pdfFilename);
            
            // Also save as JSON
            String jsonFilename = documentService.getCurrentDocument().getTitle() + ".json";
            importService.exportDocument(documentService.getCurrentDocument(), jsonFilename);
            
            printSuccess("Document exported to both PDF and JSON formats");
            printSuccess("PDF: " + pdfFilename);
            printSuccess("JSON: " + jsonFilename);
            pause(3);
        } catch (Exception e) {
            printError("Failed to export documents: " + e.getMessage());
            pause(2);
        }
    }

    // =========================================================================
    // CLOUD STORAGE OPERATIONS
    // =========================================================================

    private void cloudStorageOperations() {
        while (true) {
            clearScreen();
            printHeader("CLOUD STORAGE OPERATIONS");
            
            System.out.println("Cloud Service: " + GREEN + "Google Drive" + RESET);
            System.out.println("Status: " + 
                (cloudStorageAdapter.isCloudAvailable() ? GREEN + "Connected ✓" : YELLOW + "Authentication Required") + RESET);
            System.out.println();
            
            String[] menuItems = {
                "1. Save Document to Google Drive",
                "2. Load Document from Google Drive",
                "3. List Files in Google Drive",
                "0. Back to Main Menu"
            };
            
            for (String item : menuItems) {
                System.out.println("   " + item);
            }
            
            printSeparator();
            System.out.print(BLUE + "Choose an option (0-3): " + RESET);

            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    if (checkDocumentExists()) {
                        saveToGoogleDrive();
                    }
                    break;
                case "2":
                    loadFromGoogleDrive();
                    break;
                case "3":
                    listGoogleDriveFiles();
                    break;
                case "0":
                    return;
                default:
                    printError("Invalid choice. Please enter a number between 0 and 3.");
                    pause(2);
            }
        }
    }

    private void saveToGoogleDrive() {
        try {
            System.out.print(CYAN + "Enter filename for Google Drive: " + RESET);
            String filename = scanner.nextLine().trim();
            
            if (filename.isEmpty()) {
                filename = documentService.getCurrentDocument().getTitle() + ".json";
            }
            
            String fileId = cloudStorageAdapter.saveToCloud(documentService.getCurrentDocument(), filename);
            printSuccess("Document saved to Google Drive successfully!");
            System.out.println("File ID: " + CYAN + fileId + RESET);
            documentService.getCurrentDocument().clearModified();
            pause(3);
        } catch (Exception e) {
            printError("Failed to save to Google Drive: " + e.getMessage());
            System.out.println(YELLOW + "Please ensure you have internet connection and valid credentials." + RESET);
            pause(3);
        }
    }

    private void loadFromGoogleDrive() {
        try {
            listGoogleDriveFiles();
            System.out.print(CYAN + "Enter File ID to load (or '0' to go back): " + RESET);
            String fileId = scanner.nextLine().trim();
            
            if (fileId.equals("0")) {
                return;
            }
            
            if (!fileId.isEmpty()) {
                Document document = cloudStorageAdapter.loadFromCloud(fileId);
                documentService.setCurrentDocument(document);
                printSuccess("Document loaded from Google Drive: " + document.getTitle());
                pause(2);
            }
        } catch (Exception e) {
            printError("Failed to load from Google Drive: " + e.getMessage());
            pause(2);
        }
    }

    private void listGoogleDriveFiles() {
        try {
            List<GoogleDriveService.CloudFile> files = cloudStorageAdapter.listCloudFiles();
            System.out.println("\n" + "=".repeat(70));
            System.out.println("GOOGLE DRIVE FILES");
            System.out.println("=".repeat(70));
            
            if (files == null || files.isEmpty()) {
                System.out.println(YELLOW + "No files found in Google Drive" + RESET);
            } else {
                for (GoogleDriveService.CloudFile file : files) {
                    System.out.println("Name: " + GREEN + file.getName() + RESET);
                    System.out.println("ID: " + CYAN + file.getId() + RESET);
                    System.out.println("Type: " + file.getMimeType());
                    System.out.println("Size: " + file.getSize() + " bytes");
                    System.out.println("Created: " + file.getCreatedTime());
                    System.out.println("-".repeat(50));
                }
            }
            System.out.println("=".repeat(70));
            pause(3);
        } catch (Exception e) {
            printError("Failed to list Google Drive files: " + e.getMessage());
            pause(2);
        }
    }

    // =========================================================================
    // SYSTEM INFORMATION
    // =========================================================================

    private void showSystemInformation() {
        clearScreen();
        printHeader("SYSTEM INFORMATION");
        
        System.out.println(BOLD + "Document Editor v3.0" + RESET);
        System.out.println("Architecture: Multi-pattern Design with Cloud Integration");
        System.out.println("Active Document: " + 
            (documentService.hasDocument() ? GREEN + documentService.getCurrentDocument().getTitle() : RED + "None") + RESET);
        System.out.println("Cloud Storage: " + 
            (cloudStorageAdapter.isCloudAvailable() ? GREEN + "Google Drive Connected" : YELLOW + "Available") + RESET);
        System.out.println("PDF Export: " + GREEN + "Available" + RESET);
        System.out.println("Total Commands: " + CYAN + commandInvoker.getHistory().getUndoSize() + RESET);
        
        System.out.println("\n" + BOLD + "DESIGN PATTERNS IMPLEMENTED:" + RESET);
        String[] patterns = {
            "COMPOSITE PATTERN - Document Structure",
            "FACTORY PATTERN - Element Creation", 
            "COMMAND PATTERN - Undo/Redo",
            "VISITOR PATTERN - Operations",
            "STRATEGY PATTERN - Word Counting & PDF Export",
            "ADAPTER PATTERN - Persistence & Cloud Storage",
            "DECORATOR PATTERN - Export Formats",
            "SINGLETON PATTERN - Logger",
            "OBSERVER PATTERN - Document Changes",
            "BRIDGE PATTERN - PDF Export Strategies"
        };
        
        for (String pattern : patterns) {
            System.out.println("   " + GREEN + "✓ " + pattern + RESET);
        }
        
        System.out.println("\n" + BOLD + "FEATURES:" + RESET);
        System.out.println("   " + GREEN + "✓ PDF Export" + RESET);
        System.out.println("   " + GREEN + "✓ Google Drive Integration" + RESET);
        System.out.println("   " + GREEN + "✓ Cross-platform (Windows & Mac)" + RESET);
        
        System.out.println("\n" + YELLOW + "This application demonstrates modern software architecture with cloud integration" + RESET);
        printSeparator();
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }

    private void exitApplication() {
        clearScreen();
        printHeader("EXIT APPLICATION");
        
        if (documentService.hasDocument() && documentService.getCurrentDocument().isModified()) {
            printWarning("You have unsaved changes in your current document!");
            System.out.print(CYAN + "Do you want to save before exiting? (y/N): " + RESET);
            String saveChoice = scanner.nextLine().trim().toLowerCase();
            
            if (saveChoice.equals("y") || saveChoice.equals("yes")) {
                exportDocumentToFile();
            }
        }
        
        System.out.println("\n" + GREEN + "Thank you for using Document Editor v3.0!" + RESET);
        System.out.println(YELLOW + "Built with modern design patterns and cloud integration" + RESET);
        System.out.println(BLUE + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + RESET);
        System.out.println("\nGoodbye!");
        logger.log("Application closed by user");
        running = false;
        pause(3);
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    private void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private void printHeader(String title) {
        System.out.println(PURPLE + BOLD + title + RESET);
        printSeparator();
    }

    private void printSeparator() {
        System.out.println(CYAN + "=".repeat(60) + RESET);
    }

    private void printSuccess(String message) {
        System.out.println(GREEN + "[SUCCESS] " + message + RESET);
    }

    private void printError(String message) {
        System.out.println(RED + "[ERROR] " + message + RESET);
    }

    private void printWarning(String message) {
        System.out.println(YELLOW + "[WARNING] " + message + RESET);
    }

    private void pause(int seconds) {
        try {
            Thread.sleep(seconds * 1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Getters for testing
    public DocumentService getDocumentService() { return documentService; }
    public ExportService getExportService() { return exportService; }
    public ImportService getImportService() { return importService; }
    public Invoker getCommandInvoker() { return commandInvoker; }
    public PDFExportService getPdfExportService() { return pdfExportService; }
    public CloudStorageAdapter getCloudStorageAdapter() { return cloudStorageAdapter; }

    public void stop() {
        this.running = false;
        if (scanner != null) {
            scanner.close();
        }
        logger.log("CLI stopped");
    }
}