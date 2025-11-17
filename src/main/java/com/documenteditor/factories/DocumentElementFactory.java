package com.documenteditor.factories;

import com.documenteditor.model.DocumentElement;

public interface DocumentElementFactory {
    DocumentElement createParagraph(String text);
    DocumentElement createHeadline(String text, int level);
    DocumentElement createImage(String filename, int width, int height);
}