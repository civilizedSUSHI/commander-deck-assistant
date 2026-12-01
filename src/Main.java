import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.nio.file.Files;

/**
 * Main.java
 * 
 * Entry point for the program.
 * 
 * @author Nevan Boyle
 * 
 * @version Nov 30, 2026
 * 
 */

public class Main {

    // Loads the card database, collects user preferences, generates a deck,
    // and presents the result as a readable text representation.
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            // The database path is relative to the project root.
            // This allows the porgram to load the card database without an etxernal service.
            CardDatabase database = new CardDatabase(Path.of("data", "cards.tsv"));

            System.out.println("=== Commander Deck Assistant ===");
            System.out.println("Loaded " + database.getCards().size()
                + " cards from the database.\n");

            // Default package sizes are used when the user doesn't enter a value
            DeckConfig config = getUserConfiguration(scanner);

            System.out.println("\nGenerating deck...\n");

            DeckGenerator generator = new DeckGenerator();
            Deck deck = generator.generate(database, config);

            String deckOutput = DeckFormatter.format(deck);
            System.out.print(deckOutput);

            System.out.print("\nSave deck to generated_deck.txt? (y/n): ");
            String saveChoice = scanner.nextLine().trim();

            if (saveChoice.equalsIgnoreCase("y")) {
                try {
                    Files.writeString(Path.of("generated_deck.txt"), deckOutput);
                    System.out.println("Deck successfully saved.");
                } catch (IOException e) {
                    System.err.println("Could not save deck: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("Could not load card database: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid configuration: " + e.getMessage());
        }
    }

    private static DeckConfig getUserConfiguration(Scanner scanner) {
        System.out.println("Enter commander color identity.");
        System.out.println
            ("Use W, U, B, R, G separated by commas. Leave blank for colorless.");
        System.out.println("Example: W,U,G");

        Set<Color> colors = parseColors(scanner.nextLine());

        double budget = readDouble(scanner, "\nTotal nonland card budget ($): ");

        System.out.print("Prefer green ramp? (y/n): ");
        boolean preferGreenRamp =
            scanner.nextLine().trim().equalsIgnoreCase("y");

        Map<Purpose, Integer> targets = new EnumMap<>(Purpose.class);

        System.out.println("\nDesired package sizes (press Enter for defaults):");

        targets.put(Purpose.RAMP, readInt(scanner, "Ramp [8]: ", 8));
        targets.put(Purpose.DRAW, readInt(scanner, "Draw [8]: ", 8));
        targets.put(Purpose.REMOVAL, readInt(scanner, "Removal [8]: ", 8));
        targets.put(Purpose.PROTECTION, readInt(scanner, "Protection [8]: ", 8));
        targets.put(Purpose.STAPLE, readInt(scanner, "Staples [0]: ", 0));

        System.out.println("\nEnter card names to exclude, separated by commas.");
        System.out.print("Exclusions (leave blank for none): ");

        Set<String> exclusions = new HashSet<>();
        String exclusionInput = scanner.nextLine();

        if (!exclusionInput.isBlank()) {
            for (String name : exclusionInput.split(",")) {
                if (!name.isBlank()) {
                    exclusions.add(name.trim());
                }
            }
        }

        return new DeckConfig(colors, budget, targets, preferGreenRamp, exclusions);
    }

    private static Set<Color> parseColors(String input) {
        Set<Color> colors = EnumSet.noneOf(Color.class);

        if (input.isBlank()) {
            return colors;
        }

        for (String abbreviation : input.split(",")) {
            Color color = switch (abbreviation.trim().toUpperCase()) {
                case "W" -> Color.WHITE;
                case "U" -> Color.BLUE;
                case "B" -> Color.BLACK;
                case "R" -> Color.RED;
                case "G" -> Color.GREEN;
                default -> throw new IllegalArgumentException("Unknown color: "
                    + abbreviation);
            };

            // Reject duplicate colors
            if (!colors.add(color)) {
                throw new IllegalArgumentException("Duplicate color: " + abbreviation);
            }
        }

        return colors;
    }

    // Reads and validates a nonnegative finite budget.
    // We reject NaN and infinity, too, to ensure smooth budget comparisons.
    private static double readDouble(
        Scanner scanner, String prompt) {

        System.out.print(prompt);
        String input = scanner.nextLine().trim();

        try {
            double value = Double.parseDouble(input);

            if (!Double.isFinite(value) || value < 0) {
                throw new IllegalArgumentException
                    ("Budget must be finite and nonnegative.");
            }

            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Please enter a valid number for the budget.");
        }
    }

    private static int readInt(Scanner scanner, String prompt, int defaultValue) {

        System.out.print(prompt);
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            return defaultValue;
        }

        try {
            int value = Integer.parseInt(input);

            if (value < 0) {
                throw new IllegalArgumentException("Package counts cannot be negative.");
            }

            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Please enter a nonnegative whole number.");
        }
    }
}