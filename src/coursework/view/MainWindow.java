package coursework.view;
import javax.swing.*;
import java.awt.*;
/** View: графический интерфейс без сетевой и прикладной логики. */
public final class MainWindow extends JFrame {
    private final JTextField hostField = new JTextField("localhost", 16);
    private final JTextField portField = new JTextField("8080", 6);
    private final JTextField pathField = new JTextField("index.html", 24);
    private final JButton startButton = new JButton("Начать загрузку");
    private final JButton cancelButton = new JButton("Отменить");
    private final JTextArea logArea = new JTextArea(18, 70);
    private final JLabel statusLabel = new JLabel("Ожидание запуска.");
    private Runnable startAction;
    private Runnable cancelAction;

    public MainWindow() {
        super("Загрузчик HTML-страниц и связанных ресурсов");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(createSettings(), BorderLayout.NORTH);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Журнал операций"));
        add(scroll, BorderLayout.CENTER);
        add(createBottom(), BorderLayout.SOUTH);
        startButton.addActionListener(e -> { if (startAction != null) startAction.run(); });
        cancelButton.addActionListener(e -> { if (cancelAction != null) cancelAction.run(); });
        cancelButton.setEnabled(false);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private JPanel createSettings() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Параметры подключения"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; panel.add(new JLabel("Сервер:"), c);
        c.gridx = 1; panel.add(hostField, c);
        c.gridx = 2; panel.add(new JLabel("Порт:"), c);
        c.gridx = 3; panel.add(portField, c);
        c.gridx = 0; c.gridy = 1; panel.add(new JLabel("Начальная страница:"), c);
        c.gridx = 1; c.gridwidth = 3; c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(pathField, c);
        return panel;
    }

    private JPanel createBottom() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(startButton);
        buttons.add(cancelButton);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        panel.add(statusLabel, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    public void setStartAction(Runnable action) { startAction = action; }
    public void setCancelAction(Runnable action) { cancelAction = action; }
    public String getHost() { return hostField.getText().trim(); }
    public String getPort() { return portField.getText().trim(); }
    public String getStartPath() { return pathField.getText().trim(); }
    public void appendLog(String text) {
        logArea.append(text + System.lineSeparator());
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
    public void clearLog() { logArea.setText(""); }
    public void setStatus(String text) { statusLabel.setText(text); }
    public void setBusy(boolean busy) {
        startButton.setEnabled(!busy);
        cancelButton.setEnabled(busy);
    }
    public void showWindow() { setVisible(true); }
}
