package coursework.controller;
import coursework.model.CrawlRequest;
import coursework.model.CrawlResult;
import coursework.service.CrawlerService;
import coursework.view.MainWindow;
import javax.swing.SwingWorker;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
/** Controller MVC: принимает действия пользователя и запускает сервис. */
public final class MainController {
    private final MainWindow view;
    private SwingWorker<CrawlResult, String> worker;
    public MainController(MainWindow view) {
        this.view = view;
        view.setStartAction(this::start);
        view.setCancelAction(this::cancel);
    }
    public void show() { view.showWindow(); }

    private void start() {
        if (worker != null && !worker.isDone()) return;
        try {
            CrawlRequest request = new CrawlRequest(
                    view.getHost(), Integer.parseInt(view.getPort()), view.getStartPath());
            view.clearLog();
            view.setBusy(true);
            view.setStatus("Выполняется загрузка...");
            worker = new SwingWorker<>() {
                @Override protected CrawlResult doInBackground() throws Exception {
                    return new CrawlerService().crawl(request, this::publish, this::isCancelled);
                }
                @Override protected void process(List<String> messages) {
                    for (String message : messages) view.appendLog(message);
                }
                @Override protected void done() {
                    view.setBusy(false);
                    try {
                        CrawlResult result = get();
                        view.setStatus(result.getSummary());
                    } catch (CancellationException ex) {
                        view.setStatus("Загрузка отменена.");
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        view.setStatus("Ожидание результата прервано.");
                    } catch (ExecutionException ex) {
                        Throwable cause = ex.getCause();
                        String message = cause == null ? ex.getMessage() : cause.getMessage();
                        view.appendLog("Критическая ошибка: " + message);
                        view.setStatus("Не удалось завершить загрузку.");
                    }
                }
            };
            worker.execute();
        } catch (NumberFormatException ex) {
            view.setStatus("Порт должен быть целым числом.");
        } catch (IllegalArgumentException ex) {
            view.setStatus(ex.getMessage());
        }
    }

    private void cancel() {
        if (worker != null && !worker.isDone()) {
            worker.cancel(true);
            view.setStatus("Отправлен запрос на отмену...");
        }
    }
}
