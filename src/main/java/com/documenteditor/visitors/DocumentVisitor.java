package com.documenteditor.visitors;

import com.documenteditor.model.Document;
import com.documenteditor.model.Paragraph;
import com.documenteditor.model.Headline;
import com.documenteditor.model.Image;

public interface DocumentVisitor {
    String visit(Document document);
    String visit(Paragraph paragraph);
    String visit(Headline headline);
    String visit(Image image);
}