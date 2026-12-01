import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * CardDatabase.java
 * 
 * Loads the local card database and converts its entries
 * into Cards. Also vlaidates the database structure and rejects
 * both malformed entries and duplicate names.
 * 
 * @author Nevan Boyle
 * 
 * @version Nov 30, 2026
 * 
 */

public class CardDatabase {
    // Detects bad database files before processing
    private static final String HEADER =
        "name\tcolorIdentity\tprice\tisPermanent\tmanaValue\tpurposes";

    private final List<Card> cards;

    public CardDatabase(Path filePath) throws IOException {
        this.cards = loadCards(filePath);
    }

    // Reads database line by line, parsing and checking for duplicate card names
    private List<Card> loadCards(Path filePath) throws IOException {
        List<Card> loadedCards = new ArrayList<>();
        // HashSet is efficient duplicate detection
        Set<String> cardNames = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine();

            if (!HEADER.equals(header)) {
                throw new IOException("Invalid card database header.");
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                try {
                    Card card = parseCard(line);

                    String normalizedName = card.getName().toLowerCase(Locale.ROOT);

                    if (!cardNames.add(normalizedName)) {
                        throw new IllegalArgumentException("Duplicate card name: "
                            + card.getName());
                    }

                    loadedCards.add(card);

                } catch (RuntimeException e) {
                    throw new IOException("Error on line " + lineNumber + ": "
                        + e.getMessage(), e);
                }
            }
        }

        return List.copyOf(loadedCards);
    }

    private Card parseCard(String line) {
        // Keeps trailing blank fields in order to detect bad entries
        // that might otherwise escape undetected
        String[] fields = line.split("\t", -1);

        if (fields.length != 6) {
            throw new IllegalArgumentException("Expected 6 tab-separated fields, found "
                + fields.length);
        }

        String name = fields[0].trim();
        Set<Color> colorIdentity = parseColors(fields[1]);
        double price = Double.parseDouble(fields[2].trim());
        boolean isPermanent = parseBoolean(fields[3]);
        int manaValue = Integer.parseInt(fields[4].trim());
        Set<Purpose> purposes = parsePurposes(fields[5]);

        return new Card(name, colorIdentity, price, isPermanent, manaValue, purposes);
    }

    // Converts "WUBRG" into appropriate Color enum values.
    // Empty corresponds to colorless
    private Set<Color> parseColors(String value) {
        Set<Color> colors = EnumSet.noneOf(Color.class);

        if (value.isBlank() || value.trim().equals("-")) {
            return colors;
        }

        for (String abbreviation : value.split(",")) {
            Color color = switch (abbreviation.trim().toUpperCase()) {
                case "W" -> Color.WHITE;
                case "U" -> Color.BLUE;
                case "B" -> Color.BLACK;
                case "R" -> Color.RED;
                case "G" -> Color.GREEN;
                default -> throw new IllegalArgumentException("Unknown color: "
                    + abbreviation);
            };

            colors.add(color);
        }

        return colors;
    }
    // Converts purposes separated by semicolons into Purpose enum values
    private Set<Purpose> parsePurposes(String value) {
        Set<Purpose> purposes = EnumSet.noneOf(Purpose.class);

        if (value.isBlank() || value.trim().equals("-")) {
            return purposes;
        }

        for (String purpose : value.split(";")) {
            purposes.add(Purpose.valueOf(purpose.trim().toUpperCase()));
        }

        return purposes;
    }
    // This makes it so we only accept explicit answers of true or false.
    // Boolean.parseBoolean() normally treats invalid input as false.
    private boolean parseBoolean(String value) {
        return switch (value.trim().toLowerCase()) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("Invalid boolean value: "
                + value);
        };
    }

    public List<Card> getCards() {
        return cards;
    }
}