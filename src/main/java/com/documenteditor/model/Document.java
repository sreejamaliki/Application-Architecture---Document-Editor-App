package com.documenteditor.model;

import com.documenteditor.visitors.DocumentVisitor;
import com.documenteditor.observer.DocumentSubject;
import com.documenteditor.observer.DocumentObserver;
import java.util.ArrayList;
import java.util.List;

public class Document implements DocumentElement, DocumentSubject {
    private String title;
    private List<DocumentElement> elements;
    private List<DocumentObserver> observers;
    private boolean modified;

    public Document(String title) {
        this.title = title;
        this.elements = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.modified = false;
    }

    public void addElement(DocumentElement element) {
        elements.add(element);
        setModified(true);
        notifyObservers();
    }

    public void removeElement(DocumentElement element) {
        elements.remove(element);
        setModified(true);
        notifyObservers();
    }

    public List<DocumentElement> getElements() {
        return new ArrayList<>(elements);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        setModified(true);
    }

    @Override
    public void render() {
        System.out.println("\n=== Document: " + title + " ===");
        for (DocumentElement element : elements) {
            element.render();
        }
        System.out.println("=== End of Document ===\n");
    }

    @Override
    public String accept(DocumentVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public DocumentElement clone() {
        Document cloned = new Document(this.title + " (Copy)");
        for (DocumentElement element : elements) {
            cloned.addElement(element.clone());
        }
        return cloned;
    }

    @Override
    public String getType() {
        return "Document";
    }

    // Observer Pattern Implementation
    @Override
    public void registerObserver(DocumentObserver observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(DocumentObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (DocumentObserver observer : observers) {
            observer.update(this);
        }
    }

    public boolean isModified() {
        return modified;
    }

    public void setModified(boolean modified) {
        this.modified = modified;
        if (modified) {
            notifyObservers();
        }
    }

    public void clearModified() {
        this.modified = false;
    }
}