package coursework.model;
import coursework.service.CssParserService;
import coursework.service.HtmlParserService;
import java.util.List;
/** Изображения и другие файлы, из которых не извлекаются ссылки. */
public final class BinaryResource extends Resource {
    public BinaryResource(String path, byte[] content) { super(path, content); }
    @Override public String getType() { return "Файл"; }
    @Override public List<String> extractLinks(HtmlParserService html, CssParserService css) { return List.of(); }
}
