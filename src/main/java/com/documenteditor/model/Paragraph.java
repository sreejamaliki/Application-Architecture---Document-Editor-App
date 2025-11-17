package com.documenteditor.model;

import com.documenteditor.visitors.DocumentVisitor;

public class Paragraph implements DocumentElement {
    private String text;

    public Paragraph(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public void render() {
        System.out.println("Paragraph: " + text);
    }

    @Override
    public String accept(DocumentVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public DocumentElement clone() {
        return new Paragraph(this.text);
    }

    @Override
    public String getType() {
        return "Paragraph";
    }
}