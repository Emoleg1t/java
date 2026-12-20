import java.awt.*;
import javax.swing.*;

public class SimpleCalc extends JFrame {

    private final JLabel screen = new JLabel("0", SwingConstants.RIGHT);
    private double acc = 0;        // накопленный результат
    private char op = 0;           // ожидающая операция, 0 если её нет
    private boolean fresh = true;  // следующая цифра начинает новое число

    public SimpleCalc() {
        super("Калькулятор");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        screen.setFont(new Font("Monospaced", Font.PLAIN, 36));
        screen.setOpaque(true);
        screen.setBackground(new Color(30, 30, 30));
        screen.setForeground(Color.WHITE);
        screen.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        add(screen, BorderLayout.NORTH);

        String[] keys = {
                "C", "DEL", "+/-", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "="
        };

        JPanel pad = new JPanel(new GridLayout(5, 4, 4, 4));
        pad.setBackground(Color.DARK_GRAY);
        for (String k : keys) {
            JButton b = new JButton(k);
            b.setFont(new Font("SansSerif", Font.BOLD, 20));
            b.addActionListener(e -> press(k));
            pad.add(b);
        }
        pad.add(new JLabel()); // пустая ячейка, чтобы сетка была ровной
        add(pad, BorderLayout.CENTER);

        pack();
        setSize(320, 430);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void press(String k) {
        try {
            switch (k) {
                case "C":
                    reset();
                    break;
                case "DEL":
                    if (!fresh) {
                        String t = screen.getText();
                        t = t.substring(0, t.length() - 1);
                        if (t.isEmpty() || t.equals("-")) t = "0";
                        screen.setText(t);
                    }
                    break;
                case "+/-":
                    toggleSign();
                    break;
                case "+": case "-": case "*": case "/":
                    applyPending();
                    op = k.charAt(0);
                    fresh = true;
                    break;
                case "=":
                    applyPending();
                    op = 0;
                    fresh = true;
                    break;
                default: // цифра или точка
                    typeDigit(k);
            }
        } catch (ArithmeticException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            reset();
        }
    }

    private void typeDigit(String k) {
        if (fresh) {
            screen.setText(k.equals(".") ? "0." : k);
            fresh = false;
        } else if (k.equals(".")) {
            if (!screen.getText().contains(".")) screen.setText(screen.getText() + ".");
        } else {
            String t = screen.getText();
            screen.setText(t.equals("0") ? k : t + k);
        }
    }

    private void toggleSign() {
        String t = screen.getText();
        if (t.equals("0")) return;
        screen.setText(t.startsWith("-") ? t.substring(1) : "-" + t);
    }

    // забираем число с экрана и выполняем отложенную операцию
    private void applyPending() {
        double cur = Double.parseDouble(screen.getText());
        if (op == 0) {
            acc = cur;
        } else {
            acc = calc(acc, cur, op);
        }
        screen.setText(format(acc));
    }

    private double calc(double a, double b, char o) {
        switch (o) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            default:
                if (b == 0) throw new ArithmeticException("Деление на ноль");
                return a / b;
        }
    }

    private String format(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return String.valueOf((long) v);
        }
        return String.valueOf(v);
    }

    private void reset() {
        acc = 0;
        op = 0;
        fresh = true;
        screen.setText("0");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SimpleCalc::new);
    }
}