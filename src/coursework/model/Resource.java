package coursework.model;
import coursework.service.CssParserService;
import coursework.service.HtmlParserService;
import java.io.IOException;
import java.util.List;
/** Базовый тип ресурса; конкретные наследники определяют обработку содержимого. */
public abstract class Resource {
    private final String path;
    private final byte[] content;
    protected Resource(String path, byte[] content) { this.path = path; this.content = content.clone(); }
    public String getPath() { return path; }
    public byte[] getContent() { return content.clone(); }
    public abstract String getType();
    public abstract List<String> extractLinks(HtmlParserService html, CssParserService css) throws IOException;
}
