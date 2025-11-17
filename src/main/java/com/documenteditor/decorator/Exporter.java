package com.documenteditor.decorator;

public interface Exporter {
    String export(String content);
    String getDescription();
}