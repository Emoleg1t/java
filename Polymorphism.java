// Польза: касса просто вызывает pay(), а каждый способ оплаты сам знает, что делать
abstract class Payment {
    abstract String pay(int sum);
}

class CardPayment extends Payment {
    @Override
    String pay(int sum) {
        return "оплата картой: " + sum + " руб.";
    }
}

class CashPayment extends Payment {
    @Override
    String pay(int sum) {
        return "оплата наличными: " + sum + " руб.";
    }
}

// Вред: чек сам разбирает, какой это тип, через instanceof
// новый способ оплаты придётся дописывать сюда
class BadReceipt {
    String print(Object payment, int sum) {
        if (payment instanceof CardPayment) {
            return "чек: карта, " + sum + " руб.";
        } else if (payment instanceof CashPayment) {
            return "чек: наличные, " + sum + " руб.";
        } else {
            return "чек: неизвестно, " + sum + " руб.";
        }
    }
}

class Checkout {
    public static void main(String[] args) {
        Payment[] payments = { new CardPayment(), new CashPayment() };

        // одна и та же строчка, а результат разный
        for (Payment p : payments) {
            System.out.println(p.pay(500));
        }

        BadReceipt receipt = new BadReceipt();
        System.out.println(receipt.print(new CardPayment(), 500));
    }
}