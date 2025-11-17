package com.documenteditor.observer;

import com.documenteditor.model.Document;
import com.documenteditor.singleton.Logger;

public class UIObserver implements DocumentObserver {
    private Logger logger;

    public UIObserver() {
        this.logger = Logger.getInstance();
    }

    @Override
    public void update(Document document) {
        if (document.isModified()) {
            logger.log("Document modified: " + document.getTitle());
            System.out.println("\n*** Document '" + document.getTitle() + "' has been modified ***");
        }
    }
}