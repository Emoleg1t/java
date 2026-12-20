import java.awt.*;
import javax.swing.*;

class Layouts extends JFrame {

    Layouts() {
        super("Три менеджера компоновки");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Менеджер самого окна: GridLayout делит окно на две равные колонки.
        // Дальше в каждую колонку кладём отдельную панель со своим менеджером.
        setLayout(new GridLayout(1, 2, 8, 8));

        add(borderPanel());
        add(flowPanel());

        setSize(640, 320);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Панель с BorderLayout: пять зон, центр растягивается на всё свободное место
    private JPanel borderPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("JPanel → BorderLayout"));

        panel.add(new JButton("Север"), BorderLayout.NORTH);
        panel.add(new JButton("Юг"), BorderLayout.SOUTH);
        panel.add(new JButton("Запад"), BorderLayout.WEST);
        panel.add(new JButton("Восток"), BorderLayout.EAST);
        panel.add(new JLabel("Центр тянется", SwingConstants.CENTER), BorderLayout.CENTER);

        return panel;
    }

    // Панель с FlowLayout: кнопки идут в строку слева направо и переносятся при уменьшении окна
    private JPanel flowPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("JPanel → FlowLayout"));

        for (int i = 1; i <= 6; i++) {
            panel.add(new JButton("Кнопка " + i));
        }

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Layouts::new);
    }
}
