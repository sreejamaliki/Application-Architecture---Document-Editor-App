package com.documenteditor.visitors;

import com.documenteditor.model.Document;
import com.documenteditor.model.Paragraph;
import com.documenteditor.model.Headline;
import com.documenteditor.model.Image;

public class RenderVisitor implements DocumentVisitor {
    private StringBuilder renderBuilder;

    public RenderVisitor() {
        this.renderBuilder = new StringBuilder();
    }

    @Override
    public String visit(Document document) {
        renderBuilder.setLength(0);
        renderBuilder.append("\n=== Document: ").append(document.getTitle()).append(" ===\n");
        
        for (var element : document.getElements()) {
            if (element instanceof Paragraph) {
                visit((Paragraph) element);
            } else if (element instanceof Headline) {
                visit((Headline) element);
            } else if (element instanceof Image) {
                visit((Image) element);
            }
        }
        
        renderBuilder.append("=== End of Document ===\n");
        return renderBuilder.toString();
    }

    @Override
    public String visit(Paragraph paragraph) {
        renderBuilder.append("Paragraph: ").append(paragraph.getText()).append("\n");
        return renderBuilder.toString();
    }

    @Override
    public String visit(Headline headline) {
        renderBuilder.append("H").append(headline.getLevel()).append(": ")
                    .append(headline.getText()).append("\n");
        return renderBuilder.toString();
    }

    @Override
    public String visit(Image image) {
        renderBuilder.append("Image: ").append(image.getFilename())
                    .append(" (").append(image.getWidth()).append("x")
                    .append(image.getHeight()).append(")\n");
        return renderBuilder.toString();
    }
}