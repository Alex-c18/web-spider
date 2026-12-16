package coursework.model;
import coursework.service.CssParserService;
import coursework.service.HtmlParserService;
import java.io.IOException;
import java.util.List;
public final class HtmlResource extends Resource {
    public HtmlResource(String path, byte[] content) { super(path, content); }
    @Override public String getType() { return "HTML"; }
    @Override public List<String> extractLinks(HtmlParserService html, CssParserService css) throws IOException {
        return html.extractLinks(getContent());
    }
}
