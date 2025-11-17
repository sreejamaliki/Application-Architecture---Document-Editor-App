package com.documenteditor.model;

import com.documenteditor.visitors.DocumentVisitor;

public class Image implements DocumentElement {
    private String filename;
    private int width;
    private int height;

    public Image(String filename, int width, int height) {
        this.filename = filename;
        this.width = width;
        this.height = height;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    @Override
    public void render() {
        System.out.println("Image: " + filename + " (" + width + "x" + height + ")");
    }

    @Override
    public String accept(DocumentVisitor visitor) {
        return visitor.visit(this);
    }

    @Override
    public DocumentElement clone() {
        return new Image(this.filename, this.width, this.height);
    }

    @Override
    public String getType() {
        return "Image";
    }
}