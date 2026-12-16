package coursework.client;
import coursework.controller.MainController;
import coursework.view.MainWindow;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
public final class ClientMain {
    private ClientMain() {}
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            MainWindow window = new MainWindow();
            new MainController(window).show();
        });
    }
}
