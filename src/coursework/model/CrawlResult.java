package coursework.model;
/** Счётчики результата обхода. */
public final class CrawlResult {
    private int downloadedFiles;
    private int uploadedFiles;
    private int errors;
    public void addDownloadedFile() { downloadedFiles++; }
    public void addUploadedFile() { uploadedFiles++; }
    public void addError() { errors++; }
    public int getDownloadedFiles() { return downloadedFiles; }
    public int getUploadedFiles() { return uploadedFiles; }
    public int getErrors() { return errors; }
    public String getSummary() {
        return "Загрузка завершена. Скачано файлов: " + downloadedFiles
                + "; передано на сервер: " + uploadedFiles + "; ошибок: " + errors + ".";
    }
}
