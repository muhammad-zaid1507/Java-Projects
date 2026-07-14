import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WordList {
    private List<String> words;

    public WordList() {
        words = new ArrayList<>();
        words.add("apple");
        words.add("banana");
        words.add("cherry");
        words.add("grape");
        words.add("orange");
    }

    public String getRandomWord() {
        Random rand = new Random();
        return words.get(rand.nextInt(words.size()));
    }
}