package com.documenteditor.decorator;

public class CSSDecorator extends ExporterDecorator {
    private String cssStyles;

    public CSSDecorator(Exporter exporter) {
        super(exporter);
        this.cssStyles = "body { font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; } " +
                        "h1 { color: #2c3e50; border-bottom: 2px solid #3498db; } " +
                        "h2 { color: #34495e; } h3 { color: #7f8c8d; } " +
                        "p { margin-bottom: 1.2em; } " +
                        "img { max-width: 100%; border: 1px solid #ddd; }";
    }

    @Override
    public String export(String content) {
        String baseContent = super.export(content);
        return addCSSStyles(baseContent);
    }

    private String addCSSStyles(String htmlContent) {
        int headEndIndex = htmlContent.indexOf("</head>");
        if (headEndIndex != -1) {
            String before = htmlContent.substring(0, headEndIndex);
            String after = htmlContent.substring(headEndIndex);
            return before + "<style>\n" + cssStyles + "\n</style>\n" + after;
        }
        return htmlContent;
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " with CSS";
    }
}