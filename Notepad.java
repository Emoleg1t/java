import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

class Notepad extends JFrame {

    private final JTextArea area = new JTextArea(20, 60);
    private final JLabel status = new JLabel(" ");
    private final JFileChooser chooser = new JFileChooser();
    private File file;
    private boolean dirty = false;

    Notepad() {
        super("Блокнот");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы (*.txt)", "txt"));

        area.setFont(new Font("Monospaced", Font.PLAIN, 15));
        area.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { markDirty(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { markDirty(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { markDirty(); }
        });

        add(new JScrollPane(area), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setJMenuBar(buildMenu());

        // перехват закрытия окна, чтобы спросить про несохранённые изменения
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (confirmDiscard()) dispose();
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        refreshTitle();
    }

    // Action нужен, чтобы один и тот же пункт работал и в меню, и с горячей клавишей
    private Action action(String name, int key, int modifiers, Runnable task) {
        Action a = new AbstractAction(name) {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                task.run();
            }
        };
        a.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(key, modifiers));
        return a;
    }

    private JMenuBar buildMenu() {
        int ctrl = KeyEvent.CTRL_DOWN_MASK;
        JMenu fileMenu = new JMenu("Файл");
        fileMenu.add(action("Новый", KeyEvent.VK_N, ctrl, this::newDoc));
        fileMenu.add(action("Открыть...", KeyEvent.VK_O, ctrl, this::open));
        fileMenu.add(action("Сохранить", KeyEvent.VK_S, ctrl, this::save));
        fileMenu.add(action("Сохранить как...", KeyEvent.VK_S, ctrl | KeyEvent.SHIFT_DOWN_MASK, this::saveAs));
        fileMenu.addSeparator();
        fileMenu.add(action("Выход", KeyEvent.VK_Q, ctrl, () -> {
            if (confirmDiscard()) dispose();
        }));

        JMenuBar bar = new JMenuBar();
        bar.add(fileMenu);
        return bar;
    }

    private void newDoc() {
        if (!confirmDiscard()) return;
        area.setText("");
        file = null;
        dirty = false;
        refreshTitle();
    }

    private void open() {
        if (!confirmDiscard()) return;
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File f = chooser.getSelectedFile();
        try {
            area.setText(Files.readString(f.toPath(), StandardCharsets.UTF_8));
            area.setCaretPosition(0);
            file = f;
            dirty = false;
            refreshTitle();
            status.setText("Открыт: " + f.getAbsolutePath());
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
        // если пользователь не написал расширение, добавляем .txt
        if (!f.getName().contains(".")) {
            f = new File(f.getParentFile(), f.getName() + ".txt");
        }
        write(f);
    }

    private void write(File f) {
        try {
            Files.writeString(f.toPath(), area.getText(), StandardCharsets.UTF_8);
            file = f;
            dirty = false;
            refreshTitle();
            status.setText("Сохранено: " + f.getName());
        } catch (IOException ex) {
            showError("Не получилось сохранить файл: " + ex.getMessage());
        }
    }

    // true, если можно продолжать (изменений нет или пользователь решил их отбросить)
    private boolean confirmDiscard() {
        if (!dirty) return true;
        int answer = JOptionPane.showConfirmDialog(this,