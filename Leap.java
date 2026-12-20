import java.util.Scanner;

class BadYearException extends Exception {
    BadYearException(String message) {
        super(message);
    }
}

class Leap {

    // проверяет строку и возвращает год, если что-то не так, кидает свое исключение
    static int readYear(String text) throws BadYearException {
        if (text.isEmpty()) {
            throw new BadYearException("строка пустая");
        }
        for (char c : text.toCharArray()) {
            if (!Character.isDigit(c)) {
                throw new BadYearException("в году только цифры, а не: " + text);
            }
        }
        if (text.length() > 4) {
            throw new BadYearException("слишком длинное число: " + text);
        }
        int year = Integer.parseInt(text);
        if (year == 0) {
            throw new BadYearException("нулевого года не бывает");
        }
        return year;
    }

    static boolean isLeap(int year) {
        if (year % 400 == 0) return true;
        if (year % 100 == 0) return false;
        return year % 4 == 0;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Введите год (или exit для выхода): ");
            String text = sc.nextLine().trim();

            if (text.equals("exit")) {
                break;
            }

            try {
                int year = readYear(text);
                String answer = isLeap(year) ? "високосный" : "не високосный";
                System.out.println("Год " + year + " — " + answer);
                break;
            } catch (BadYearException e) {
                System.out.println("Неверный ввод: " + e.getMessage() + ". Попробуйте ещё раз.");
            }
        }

        sc.close();
    }
}