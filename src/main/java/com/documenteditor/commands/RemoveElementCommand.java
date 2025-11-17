package com.documenteditor.commands;

import com.documenteditor.model.Document;
import com.documenteditor.model.DocumentElement;
import com.documenteditor.singleton.Logger;

public class RemoveElementCommand implements Command {
    private Document document;
    private DocumentElement element;
    private int position;
    private Logger logger = Logger.getInstance();

    public RemoveElementCommand(Document document, DocumentElement element) {
        this.document = document;
        this.element = element;
        this.position = document.getElements().indexOf(element);
    }

    @Override
    public void execute() {
        document.removeElement(element);
        logger.log("Executed: Removed " + element.getType() + " from document");
    }

    @Override
    public void undo() {
        document.getElements().add(position, element);
        document.setModified(true);
        logger.log("Undone: Restored " + element.getType() + " to document");
    }

    @Override
    public String getDescription() {
        return "Remove " + element.getType() + " from document";
    }
}