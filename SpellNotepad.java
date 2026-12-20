import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

class SpellNotepad extends JFrame {

    // ошибочное написание (в нижнем регистре) -> правильное
    private static final Map<String, String> FIXES = Map.of(
            "програма", "программа",
            "компютер", "компьютер",
            "алгаритм", "алгоритм",
            "магазын", "магазин",
            "телефан", "телефон"
    );

    private static final Pattern WORD = Pattern.compile("\\p{L}+");

    private final JTextArea area = new JTextArea(20, 60);
    private final JLabel status = new JLabel(" ");
    private final JFileChooser chooser = new JFileChooser();
    private File file;

    // меняется при каждом изменении текста; фоновая проверка не применит результат, если текст уже другой
    private final AtomicLong version = new AtomicLong();

    // фоновый поток для проверки, daemon, чтобы не мешал закрытию программы
    private final ExecutorService checker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "spell-checker");
        t.setDaemon(true);
        return t;
    });

    // запуск проверки после паузы в наборе (1.5 секунды без правок)
    private final Timer idleTimer = new Timer(1500, e -> runCheck());

    SpellNotepad() {
        super("Блокнот с проверкой");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы (*.txt)", "txt"));

        area.setFont(new Font("Monospaced", Font.PLAIN, 15));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        area.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { changed(); }
            public void removeUpdate(DocumentEvent e) { changed(); }
            public void changedUpdate(DocumentEvent e) { changed(); }
        });

        // Запуск по пробелу или Enter: срабатываем после вставки символа, поэтому keyReleased
        area.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) {
                    runCheck();
                }
            }
        });

        add(new JScrollPane(area), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setJMenuBar(buildMenu());

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void changed() {
        version.incrementAndGet();
        idleTimer.restart();
    }

    // Вызывается в EDT: копирует текст и отдаёт проверку фоновому потоку
    private void runCheck() {
        idleTimer.stop();
        final String snapshot = area.getText();
        final int caret = area.getCaretPosition();
        final long ver = version.get();

        checker.submit(() -> {
            Fix fix = correct(snapshot, caret);
            if (fix == null) return;

            // Менять JTextArea можно только в EDT
            SwingUtilities.invokeLater(() -> {
                if (version.get() != ver) return; // пользователь уже печатает дальше, не трогаем текст
                area.setText(fix.text());
                area.setCaretPosition(fix.caret());
                status.setText("Исправлено слов: " + fix.count());
            });
        });
    }

    // результат проверки: новый текст, позиция курсора и количество исправлений
    private record Fix(String text, int caret, int count) {}

    // Ищет слова из словаря и заменяет их; курсор сдвигаем на разницу длин исправленных слов перед ним
    private Fix correct(String text, int caret) {
        Matcher m = WORD.matcher(text);
        StringBuilder out = new StringBuilder();
        int last = 0;
        int count = 0;
        int newCaret = caret;

        while (m.find()) {
            String word = m.group();
            String fixed = fixWord(word);
            if (fixed == null) continue;

            out.append(text, last, m.start()).append(fixed);
            if (m.end() <= caret) {
                newCaret += fixed.length() - word.length();
            }
            last = m.end();
            count++;
        }

        if (count == 0) return null;
        out.append(text.substring(last));
        return new Fix(out.toString(), newCaret, count);
    }

    // сохраняем заглавную букву, если она была в исходном слове
    private String fixWord(String word) {
        String fix = FIXES.get(word.toLowerCase());
        if (fix == null) return null;
        if (Character.isUpperCase(word.charAt(0))) {
            return Character.toUpperCase(fix.charAt(0)) + fix.substring(1);
        }
        return fix;
    }

    private JMenuBar buildMenu() {
        JMenu fileMenu = new JMenu("Файл");
        fileMenu.add(menuItem("Открыть...", KeyEvent.VK_O, e -> open()));
        fileMenu.add(menuItem("Сохранить", KeyEvent.VK_S, e -> save()));
        fileMenu.add(menuItem("Сохранить как...", KeyEvent.VK_S,
                KeyEvent.SHIFT_DOWN_MASK, e -> saveAs()));
        fileMenu.addSeparator();
        fileMenu.add(menuItem("Выход", KeyEvent.VK_Q, e -> dispose()));

        JMenuBar bar = new JMenuBar();
        bar.add(fileMenu);
        return bar;
    }

    private JMenuItem menuItem(String text, int key, java.awt.event.ActionListener listener) {
        return menuItem(text, key, 0, listener);
    }

    private JMenuItem menuItem(String text, int key, int extraMask,
                               java.awt.event.ActionListener listener) {
        JMenuItem item = new JMenuItem(text);
        item.setAccelerator(KeyStroke.getKeyStroke(key, KeyEvent.CTRL_DOWN_MASK | extraMask));
        item.addActionListener(listener);
        return item;
    }

    private void open() {
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = chooser.getSelectedFile();
        try {
            area.setText(Files.readString(f.toPath(), StandardCharsets.UTF_8));
            area.setCaretPosition(0);
            file = f;
            setTitle(f.getName() + " — Блокнот с проверкой");
            status.setText("Открыт: " + f.getName());
        } catch (IOException ex) {
            showError("Не получилось открыть файл: " + ex.getMessage());
        }
    }

    private void save() {
        if (file == null) {
            saveAs();
        } else {
            write(file);
        }
    }

    private void saveAs() {
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = chooser.getSelectedFile();
        if (!f.getName().contains(".")) {
            f = new File(f.getParentFile(), f.getName() + ".txt");
        }
        write(f);
    }

    private void write(File f) {
        try {
            Files.writeString(f.toPath(), area.getText(), StandardCharsets.UTF_8);
            file = f;
            setTitle(f.getName() + " — Блокнот с проверкой");
            status.setText("Сохранено: " + f.getName());
        } catch (IOException ex) {
            showError("Не получилось сохранить файл: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SpellNotepad::new);
    }
}
