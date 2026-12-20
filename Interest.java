import java.util.Scanner;

class Interest {

    // сколько будет через n периодов при проценте p
    static double grow(double start, double percent, int n) {
        return start * Math.pow(1 + percent / 100, n);
    }

    // какой процент нужен, чтобы из start получить target за n периодов
    static double findPercent(double start, double target, int n) {
        return (Math.pow(target / start, 1.0 / n) - 1) * 100;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Начальная сумма: ");
        double start = sc.nextDouble();

        System.out.print("Процент за период: ");
        double percent = sc.nextDouble();

        System.out.print("Количество периодов: ");
        int n = sc.nextInt();

        sc.close();

        if (start <= 0 || n <= 0 || percent <= -100) {
            System.out.println("Некорректные данные: сумма и периоды должны быть больше нуля, процент больше -100");
            return;
        }

        double result = grow(start, percent, n);
        System.out.printf("Итог через %d периодов: %.2f%n", n, result);

        double backPercent = findPercent(start, result, n);
        System.out.printf("Обратный расчёт: из %.2f в %.2f за %d периодов нужен процент %.4f%n",
                start, result, n, backPercent);
    }
}