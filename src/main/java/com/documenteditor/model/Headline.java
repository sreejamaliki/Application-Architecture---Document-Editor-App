package com.documenteditor.model;

import com.documenteditor.visitors.DocumentVisitor;

public class Headline implements DocumentElement {
    private String text;
    private int level;

    public Headline(String text, int level) {
        this.text = text;
        setLevel(level);
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        if (level < 1 || level > 3) {
            throw new IllegalArgumentException("Headline level must be between 1 and 3");
        }
        this.level = level;
    }

    @Override
    public void render() {
        System.out.println("H" + level + ": " + text);
    }

    @Override
    public String accept(DocumentVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public DocumentElement clone() {
        return new Headline(this.text, this.level);
    }

    @Override
    public String getType() {
        return "Headline";
    }
}