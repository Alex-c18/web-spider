package coursework.service;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
/** Извлекает href/src и другие статические ссылки из HTML. */
public final class HtmlParserService {
    public List<String> extractLinks(byte[] bytes) throws IOException {
        String html = new String(bytes, StandardCharsets.UTF_8);
        Set<String> links = new LinkedHashSet<>();
        new ParserDelegator().parse(new StringReader(html), new HTMLEditorKit.ParserCallback() {
            @Override public void handleStartTag(HTML.Tag tag, MutableAttributeSet attrs, int pos) {
                collect(attrs, links);
            }
            @Override public void handleSimpleTag(HTML.Tag tag, MutableAttributeSet attrs, int pos) {
                collect(attrs, links);
            }
        }, true);
        return new ArrayList<>(links);
    }
    private void collect(MutableAttributeSet attrs, Set<String> links) {
        add(attrs, HTML.Attribute.HREF, links);
        add(attrs, HTML.Attribute.SRC, links);
        add(attrs, "poster", links);
        add(attrs, "data", links);
        Object srcset = attrs.getAttribute("srcset");
        if (srcset != null) {
            for (String item : srcset.toString().split(",")) {
                String[] parts = item.trim().split("\\s+");
                if (parts.length > 0 && !parts[0].isBlank()) links.add(parts[0]);
            }
        }
    }
    private void add(MutableAttributeSet attrs, Object key, Set<String> links) {
        Object value = attrs.getAttribute(key);
        if (value != null && !value.toString().isBlank()) links.add(value.toString().trim());
    }
}
