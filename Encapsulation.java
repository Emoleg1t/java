class Cart {
    private double total;

    public Cart() {
        total = 0;
    }

    public double getTotal() {
        return total;
    }

    // сумма не может быть отрицательной, иначе корзина сломается
    public void addItem(double price) {
        if (price < 0) {
            System.out.println("цена не может быть отрицательной");
            return;
        }
        total += price;
    }
}

class Bag {
    // Вред: поле открыто, любой может написать bag.weight = -5 и никто не заметит
    public double weight;
}
