package com.documenteditor.adapter;

public class JSONSerializationLibrary {
    public String stringify(Object object) {
        return "{\"serialized\": \"" + object.toString().replace("\"", "\\\"") + "\"}";
    }
    
    public Object parse(String jsonString) {
        if (jsonString.startsWith("{\"serialized\": \"") && jsonString.endsWith("\"}")) {
            return jsonString.substring(16, jsonString.length() - 2).replace("\\\"", "\"");
        }
        return jsonString;
    }
}