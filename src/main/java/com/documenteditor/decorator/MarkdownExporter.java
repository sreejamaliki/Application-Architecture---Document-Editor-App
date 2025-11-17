package com.documenteditor.decorator;

public class MarkdownExporter implements Exporter {
    @Override
    public String export(String htmlContent) {
        String markdown = htmlContent
            .replaceAll("<!DOCTYPE[^>]*>", "")
            .replaceAll("<html[^>]*>", "")
            .replaceAll("</html>", "")
            .replaceAll("<head>.*?</head>", "")
            .replaceAll("<body>", "")
            .replaceAll("</body>", "")
            .replaceAll("<title>.*?</title>", "")
            .replaceAll("<h1>(.*?)</h1>", "# $1\n\n")
            .replaceAll("<h2>(.*?)</h2>", "## $1\n\n")
            .replaceAll("<h3>(.*?)</h3>", "### $1\n\n")
            .replaceAll("<p>(.*?)</p>", "$1\n\n")
            .replaceAll("<img[^>]*src=\"([^\"]*)\"[^>]*>", "![Image]($1)")
            .replaceAll("&amp;", "&")
            .replaceAll("&lt;", "<")
            .replaceAll("&gt;", ">")
            .replaceAll("&quot;", "\"")
            .replaceAll("&#39;", "'")
            .replaceAll("\\s+", " ")
            .trim();
        
        return "# " + extractTitle(htmlContent) + "\n\n" + markdown;
    }

    private String extractTitle(String htmlContent) {
        int titleStart = htmlContent.indexOf("<title>");
        if (titleStart != -1) {
            titleStart += 7;
            int titleEnd = htmlContent.indexOf("</title>", titleStart);
            if (titleEnd != -1) {
                return htmlContent.substring(titleStart, titleEnd);
            }
        }
        return "Document";
    }

    @Override
    public String getDescription() {
        return "Markdown";
    }
}