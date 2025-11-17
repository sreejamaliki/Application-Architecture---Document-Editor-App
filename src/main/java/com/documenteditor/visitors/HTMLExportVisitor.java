package com.documenteditor.visitors;

import com.documenteditor.model.Document;
import com.documenteditor.model.Paragraph;
import com.documenteditor.model.Headline;
import com.documenteditor.model.Image;

public class HTMLExportVisitor implements DocumentVisitor {
    private StringBuilder htmlBuilder;

    public HTMLExportVisitor() {
        this.htmlBuilder = new StringBuilder();
    }

    @Override
    public String visit(Document document) {
        htmlBuilder.setLength(0);
        htmlBuilder.append("<!DOCTYPE html>\n");
        htmlBuilder.append("<html>\n<head>\n");
        htmlBuilder.append("<title>").append(escapeHtml(document.getTitle())).append("</title>\n");
        htmlBuilder.append("</head>\n<body>\n");
        htmlBuilder.append("<h1>").append(escapeHtml(document.getTitle())).append("</h1>\n");
        
        for (var element : document.getElements()) {
            if (element instanceof Paragraph) {
                visit((Paragraph) element);
            } else if (element instanceof Headline) {
                visit((Headline) element);
            } else if (element instanceof Image) {
                visit((Image) element);
            }
        }
        
        htmlBuilder.append("</body>\n</html>");
        return htmlBuilder.toString();
    }

    @Override
    public String visit(Paragraph paragraph) {
        htmlBuilder.append("<p>").append(escapeHtml(paragraph.getText())).append("</p>\n");
        return htmlBuilder.toString();
    }

    @Override
    public String visit(Headline headline) {
        htmlBuilder.append("<h").append(headline.getLevel()).append(">")
                  .append(escapeHtml(headline.getText())).append("</h")
                  .append(headline.getLevel()).append(">\n");
        return htmlBuilder.toString();
    }

    @Override
    public String visit(Image image) {
        htmlBuilder.append("<img src=\"").append(escapeHtml(image.getFilename()))
                  .append("\" width=\"").append(image.getWidth())
                  .append("\" height=\"").append(image.getHeight())
                  .append("\" alt=\"").append(escapeHtml(image.getFilename())).append("\">\n");
        return htmlBuilder.toString();
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
}