package com.documenteditor.model;

import com.documenteditor.visitors.DocumentVisitor;

public interface DocumentElement {
    void render();
    String accept(DocumentVisitor visitor);
    DocumentElement clone();
    String getType();
}