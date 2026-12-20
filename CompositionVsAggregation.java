// Композиция: тесто создаётся внутри пиццы и существует только в ней
class Dough {
    void rise() { System.out.println("тесто подходит"); }
}

class Pizza {
    private final Dough dough = new Dough();

    void cook() {
        dough.rise();
        System.out.println("пицца готова");
    }
}

// Агрегация: песни создаются отдельно, плейлист их только хранит
class Song {
    final String title;

    Song(String title) {
        this.title = title;
    }
}

class Playlist {
    private final List<Song> songs = new ArrayList<>();

    void add(Song s) {
        songs.add(s);
    }

    void show() {
        for (Song s : songs) System.out.println("Трек: " + s.title);
    }
}

public class Main {
    public static void main(String[] args) {
        Pizza pizza = new Pizza();
        pizza.cook();

        Song song = new Song("Ночной город");
        Playlist playlist = new Playlist();
        playlist.add(song);
        playlist.show();

        playlist = null;
        System.out.println("Песня осталась: " + song.title);
    }
}