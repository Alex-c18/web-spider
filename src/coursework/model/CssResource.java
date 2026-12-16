package coursework.model;
import coursework.service.CssParserService;
import coursework.service.HtmlParserService;
import java.util.List;
public final class CssResource extends Resource {
    public CssResource(String path, byte[] content) { super(path, content); }
    @Override public String getType() { return "CSS"; }
    @Override public List<String> extractLinks(HtmlParserService html, CssParserService css) {
        return css.extractLinks(getContent());
    }
}
