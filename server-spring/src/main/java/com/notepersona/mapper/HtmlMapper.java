package com.notepersona.mapper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

/** Turns the HTML of a problem into plain text, and keeps powers: 10<sup>5</sup> becomes 10^5. */
@Component
public class HtmlMapper {

    public String toPlainText(String text) {
        if (text == null) {
            return "";
        }
        // Text without a closing tag is already plain text or Markdown
        if (!text.contains("</")) {
            return text.trim();
        }

        Element body = Jsoup.parse(text).body();
        for (Element power : body.select("sup")) {
            addSign(power, "^");
        }
        for (Element index : body.select("sub")) {
            addSign(index, "_");
        }
        for (Element listItem : body.select("li")) {
            listItem.prependText("- ");
        }
        for (Element block : body.select("p, li, pre, div, tr, h1, h2, h3, h4")) {
            block.appendText("\n");
        }
        return removeEmptyLines(body.wholeText());
    }

    /** 5 becomes ^5, and n-1 becomes ^(n-1). Some pages have empty tags, they stay as they are. */
    private void addSign(Element element, String sign) {
        String text = element.text();
        if (!text.isBlank()) {
            boolean isSimple = text.matches("-?\\w+");
            element.text(sign + (isSimple ? text : "(" + text + ")"));
        }
    }

    private String removeEmptyLines(String text) {
        return text
                .replace('\u00a0', ' ')
                .replaceAll("[ \\t]+\\n", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}
