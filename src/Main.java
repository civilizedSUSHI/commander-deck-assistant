import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        try {
            CardDatabase database = new CardDatabase(Path.of("data", "cards.tsv"));

            System.out.println("Loaded " + database.getCards().size() + " cards.");

            for (Card card : database.getCards()) {
                System.out.println(card);
            }

        } catch (IOException e) {
            System.err.println("Could not load card database: " + e.getMessage());
        }
    }
}
