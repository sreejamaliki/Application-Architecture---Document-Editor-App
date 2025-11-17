package com.documenteditor.adapter;

import com.documenteditor.model.Document;
import com.documenteditor.model.DocumentElement;
import com.documenteditor.model.Paragraph;
import com.documenteditor.model.Headline;
import com.documenteditor.model.Image;

public class DocumentAdapter {
    private JSONSerializationLibrary jsonLibrary;

    public DocumentAdapter() {
        this.jsonLibrary = new JSONSerializationLibrary();
    }

    public String serializeDocument(Document document) {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{\"title\": \"").append(escapeJson(document.getTitle())).append("\", ");
        jsonBuilder.append("\"elements\": [");
        
        boolean first = true;
        for (DocumentElement element : document.getElements()) {
            if (!first) {
                jsonBuilder.append(", ");
            }
            jsonBuilder.append(serializeElement(element));
            first = false;
        }
        
        jsonBuilder.append("]}");
        return jsonLibrary.stringify(jsonBuilder.toString());
    }

    private String serializeElement(DocumentElement element) {
        if (element instanceof Paragraph) {
            Paragraph p = (Paragraph) element;
            return "{\"type\": \"paragraph\", \"text\": \"" + escapeJson(p.getText()) + "\"}";
        } else if (element instanceof Headline) {
            Headline h = (Headline) element;
            return "{\"type\": \"headline\", \"text\": \"" + escapeJson(h.getText()) + "\", \"level\": " + h.getLevel() + "}";
        } else if (element instanceof Image) {
            Image img = (Image) element;
            return "{\"type\": \"image\", \"filename\": \"" + escapeJson(img.getFilename()) + 
                   "\", \"width\": " + img.getWidth() + ", \"height\": " + img.getHeight() + "}";
        }
        return "{}";
    }

    public Document deserializeDocument(String jsonData) {
        String data = (String) jsonLibrary.parse(jsonData);
        
        String title = extractValue(data, "title");
        Document document = new Document(title);
        
        String elementsPart = data.substring(data.indexOf("\"elements\": [") + 13, data.lastIndexOf("]"));
        String[] elementStrings = elementsPart.split("},\\s*\\{");
        
        for (String elementStr : elementStrings) {
            elementStr = elementStr.replaceFirst("^\\{", "").replaceFirst("\\}$", "");
            DocumentElement element = parseElement(elementStr);
            if (element != null) {
                document.addElement(element);
            }
        }
        
        document.clearModified();
        return document;
    }

    private DocumentElement parseElement(String elementStr) {
        if (elementStr.contains("\"type\": \"paragraph\"")) {
            String text = extractValue(elementStr, "text");
            return new Paragraph(text);
        } else if (elementStr.contains("\"type\": \"headline\"")) {
            String text = extractValue(elementStr, "text");
            String levelStr = extractValue(elementStr, "level");
            int level = Integer.parseInt(levelStr);
            return new Headline(text, level);
        } else if (elementStr.contains("\"type\": \"image\"")) {
            String filename = extractValue(elementStr, "filename");
            String widthStr = extractValue(elementStr, "width");
            String heightStr = extractValue(elementStr, "height");
            int width = Integer.parseInt(widthStr);
            int height = Integer.parseInt(heightStr);
            return new Image(filename, width, height);
        }
        return null;
    }

    private String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\": \"";
        int start = json.indexOf(searchKey);
        if (start == -1) {
            searchKey = "\"" + key + "\": ";
            start = json.indexOf(searchKey);
            if (start == -1) return "";
            start += searchKey.length();
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            return json.substring(start, end);
        }
        start += searchKey.length();
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }

    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}