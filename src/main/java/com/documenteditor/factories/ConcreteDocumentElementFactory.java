package com.documenteditor.factories;

import com.documenteditor.model.DocumentElement;
import com.documenteditor.model.Paragraph;
import com.documenteditor.model.Headline;
import com.documenteditor.model.Image;

public class ConcreteDocumentElementFactory implements DocumentElementFactory {
    @Override
    public DocumentElement createParagraph(String text) {
        return new Paragraph(text);
    }

    @Override
    public DocumentElement createHeadline(String text, int level) {
        return new Headline(text, level);
    }

    @Override
    public DocumentElement createImage(String filename, int width, int height) {
        return new Image(filename, width, height);
    }
}