package coursework.service;
import coursework.model.BinaryResource;
import coursework.model.CssResource;
import coursework.model.HtmlResource;
import coursework.model.Resource;
import java.util.Locale;
public final class ResourceFactory {
    public Resource create(String path, byte[] content) {
        String name = path.toLowerCase(Locale.ROOT);
        if (name.endsWith(".html") || name.endsWith(".htm")) return new HtmlResource(path, content);
        if (name.endsWith(".css")) return new CssResource(path, content);
        return new BinaryResource(path, content);
    }
}
