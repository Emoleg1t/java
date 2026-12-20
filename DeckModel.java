import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

enum Suit { PIKI, TREFY, BUBNY, CHERVI }

enum Rank { SIX, SEVEN, EIGHT, NINE, TEN, JACK, QUEEN, KING, ACE }

// record сам сравнивает карты по полям, поэтому два одинаковых Card считаются равными
record Card(Rank rank, Suit suit) {
    @Override
    public String toString() {
        return rank + " " + suit;
    }
}

class Hand {
    private final List<Card> cards = new ArrayList<>();

    void take(Card card) {
        cards.add(card);
    }

    List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    @Override
    public String toString() {
        return "Рука: " + cards;
    }
}

class Deck {
    private final List<Card> cards = new ArrayList<>();

    Deck() {
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                cards.add(new Card(r, s));
            }
        }
    }

    void shuffle() {
        Collections.shuffle(cards);
    }

    // карта уходит из колоды и отдаётся вызывающему коду
    Card deal() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("колода пуста");
        }
        return cards.remove(cards.size() - 1);
    }

    // сдаём сразу в руку, но сначала проверяем, что карт хватит
    void dealTo(Hand hand, int count) {
        if (count > cards.size()) {
            throw new IllegalArgumentException("в колоде только " + cards.size() + " карт");
        }
        for (int i = 0; i < count; i++) {
            hand.take(deal());
        }
    }

    // возврат карты с контролем дубликатов, true если вернули, false если такая карта уже есть
    boolean giveBack(Card card) {
        if (cards.contains(card)) {
            return false;
        }
        cards.add(card);
        return true;
    }

    int size() {
        return cards.size();
    }

    @Override
    public String toString() {
        return "В колоде " + cards.size() + " карт";
    }
}

class Main {
    public static void main(String[] args) {
        Deck deck = new Deck();
        deck.shuffle();
        System.out.println(deck);

        Card top = deck.deal();
        System.out.println("Сдана карта: " + top);

        Hand hand = new Hand();
        deck.dealTo(hand, 3);
        System.out.println(hand);
        System.out.println(deck);

        System.out.println("Вернуть " + top + ": " + deck.giveBack(top));
        System.out.println("Вернуть ещё раз: " + deck.giveBack(top));
        System.out.println(deck);
    }
}