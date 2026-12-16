package coursework.service;
import coursework.common.PathUtils;
import coursework.model.CrawlRequest;
import coursework.model.CrawlResult;
import coursework.model.Resource;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
/** Обходит связанные HTML/CSS-ресурсы и передаёт скачанные файлы обратно серверу. */
public final class CrawlerService {
    private static final int MAX_RESOURCES = 500;
    private final HtmlParserService htmlParser = new HtmlParserService();
    private final CssParserService cssParser = new CssParserService();
    private final LinkResolver resolver = new LinkResolver();
    private final ResourceFactory factory = new ResourceFactory();

    public CrawlResult crawl(CrawlRequest request, Consumer<String> log,
                             BooleanSupplier cancelled) throws IOException {
        NetworkClient network = new NetworkClient(request.getHost(), request.getPort());
        CrawlResult result = new CrawlResult();
        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        String start = PathUtils.normalizeRelativePath(request.getStartPath());
        queue.add(start);

        log.accept("Подключение к " + request.getHost() + ":" + request.getPort());
        network.ping();
        log.accept("Соединение с сервером установлено.");

        while (!queue.isEmpty() && !cancelled.getAsBoolean()) {
            if (visited.size() >= MAX_RESOURCES) {
                log.accept("Достигнут лимит обхода: " + MAX_RESOURCES + " ресурсов.");
                break;
            }
            String path = queue.remove();
            if (!visited.add(path)) continue;

            log.accept("Запрос: " + path);
            byte[] content;
            try {
                content = network.download(path);
            } catch (IOException ex) {
                result.addError();
                log.accept("Не удалось скачать " + path + ": " + ex.getMessage());
                if (path.equals(start)) throw ex;
                continue;
            }

            Resource resource = factory.create(path, content);
            result.addDownloadedFile();
            log.accept("Скачан [" + resource.getType() + "]: " + path);

            try {
                network.upload(path, content);
                result.addUploadedFile();
                log.accept("Передан на сервер: " + path);
            } catch (IOException ex) {
                result.addError();
                log.accept("Ошибка отправки " + path + ": " + ex.getMessage());
            }

            List<String> links = resource.extractLinks(htmlParser, cssParser);
            for (String raw : links) {
                resolver.resolve(path, raw).ifPresent(found -> {
                    if (!visited.contains(found) && !queue.contains(found)) queue.add(found);
                });
            }
        }

        if (cancelled.getAsBoolean()) log.accept("Операция отменена пользователем.");
        log.accept(result.getSummary());
        return result;
    }
}
