package com.documenteditor.observer;

public interface DocumentSubject {
    void registerObserver(DocumentObserver observer);
    void removeObserver(DocumentObserver observer);
    void notifyObservers();
}