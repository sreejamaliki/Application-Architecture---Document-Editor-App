package com.documenteditor.strategy;

public class SimpleWordCountStrategy implements WordCountStrategy {
    @Override
    public int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        String[] words = text.trim().split("\\s+");
        return words.length;
    }
}