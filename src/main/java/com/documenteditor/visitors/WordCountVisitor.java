package com.documenteditor.visitors;

import com.documenteditor.model.Document;
import com.documenteditor.model.Paragraph;
import com.documenteditor.model.Headline;
import com.documenteditor.model.Image;
import com.documenteditor.strategy.WordCountStrategy;
import com.documenteditor.strategy.SimpleWordCountStrategy;

public class WordCountVisitor implements DocumentVisitor {
    private WordCountStrategy strategy;
    private int wordCount;

    public WordCountVisitor() {
        this.strategy = new SimpleWordCountStrategy();
        this.wordCount = 0;
    }

    public WordCountVisitor(WordCountStrategy strategy) {
        this.strategy = strategy;
        this.wordCount = 0;
    }

    @Override
    public String visit(Document document) {
        wordCount = 0;
        for (var element : document.getElements()) {
            if (element instanceof Paragraph) {
                visit((Paragraph) element);
            } else if (element instanceof Headline) {
                visit((Headline) element);
            }
        }
        return "Total words: " + wordCount;
    }

    @Override
    public String visit(Paragraph paragraph) {
        int count = strategy.countWords(paragraph.getText());
        wordCount += count;
        return String.valueOf(count);
    }

    @Override
    public String visit(Headline headline) {
        int count = strategy.countWords(headline.getText());
        wordCount += count;
        return String.valueOf(count);
    }

    @Override
    public String visit(Image image) {
        return "0";
    }

    public int getWordCount() {
        return wordCount;
    }
}