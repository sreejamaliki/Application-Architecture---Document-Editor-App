package com.documenteditor.commands;

import com.documenteditor.model.Document;
import com.documenteditor.model.DocumentElement;
import com.documenteditor.singleton.Logger;

public class AddElementCommand implements Command {
    private Document document;
    private DocumentElement element;
    private Logger logger = Logger.getInstance();

    public AddElementCommand(Document document, DocumentElement element) {
        this.document = document;
        this.element = element;
    }

    @Override
    public void execute() {
        document.addElement(element);
        logger.log("Executed: Added " + element.getType() + " to document");
    }

    @Override
    public void undo() {
        document.removeElement(element);
        logger.log("Undone: Removed " + element.getType() + " from document");
    }

    @Override
    public String getDescription() {
        return "Add " + element.getType() + " to document";
    }
}