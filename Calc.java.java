import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Calc {

    // число, оператор, число. Пробелы можно ставить или не ставить, минус перед числом допустим
    private static final Pattern EXPR =
            Pattern.compile("^\\s*(-?\\d+(?:\\.\\d+)?)\\s*([+\\-*/])\\s*(-?\\d+(?:\\.\\d+)?)\\s*$");

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Введите выражение, например: 2 * 6.5");
        String input = sc.nextLine();

        try {
            System.out.println("Результат: " + evaluate(input));
        } catch (IllegalArgumentException | ArithmeticException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        sc.close();
    }

    static double evaluate(String input) {
        Matcher m = EXPR.matcher(input);
        if (!m.matches()) {
            throw new IllegalArgumentException("нужен формат: число оператор число");
        }

        double left = Double.parseDouble(m.group(1));
        char op = m.group(2).charAt(0);
        double right = Double.parseDouble(m.group(3));

        switch (op) {
            case '+':
                return left + right;
            case '-':
                return left - right;
            case '*':
                return left * right;
            default:
                if (right == 0) {
                    throw new ArithmeticException("деление на ноль");
                }
                return left / right;
        }
    }
}