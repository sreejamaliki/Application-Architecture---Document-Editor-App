package com.documenteditor.strategy;

import java.util.regex.Pattern;

public class AdvancedWordCountStrategy implements WordCountStrategy {
    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}]+");

    @Override
    public int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        
        String cleanedText = text.replaceAll("[^\\p{L}\\s]", " ");
        var matcher = WORD_PATTERN.matcher(cleanedText);
        
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }
}