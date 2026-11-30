
import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            CardDatabase database = new CardDatabase(Path.of("data", "cards.tsv"));

            System.out.println("=== Commander Deck Assistant ===");
            System.out.println("Loaded " + database.getCards().size()
                + " cards from the database.\n");

            DeckConfig config = getUserConfiguration(scanner);

            System.out.println("\nGenerating deck...\n");

            DeckGenerator generator = new DeckGenerator();
            Deck deck = generator.generate(database, config);

            displayDeck(deck);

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

            if (!colors.add(color)) {
                throw new IllegalArgumentException("Duplicate color: " + abbreviation);
            }
        }

        return colors;
    }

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

    private static void displayDeck(Deck deck) {
        System.out.println("========== GENERATED DECK SKELETON ==========");

        for (Purpose purpose : Purpose.values()) {
            List<Card> cards = deck.getCardsForPurpose(purpose);

            System.out.println("\n" + purpose + " (" + cards.size() + "):");

            for (Card card : cards) {
                System.out.printf("  %-30s $%.2f%n", card.getName(), card.getPrice());
            }
        }

        System.out.println("\nBASIC LANDS:");

        for (Map.Entry<Color, Integer> entry
            : deck.getBasicLandCounts().entrySet()) {

            if (entry.getValue() > 0) {
                System.out.println("  " + getBasicLandName(entry.getKey()) + ": " +
                entry.getValue());
            }
        }

        if (deck.getColorlessLandCount() > 0) {
            System.out.println("  Wastes: "
                + deck.getColorlessLandCount());
        }

        System.out.println("\n========== DECK SKELETON SUMMARY ==========");
        System.out.println("Nonland cards: " + deck.getNonlandCardCount());
        System.out.println("Lands: " + deck.getLandCount());
        System.out.println("Total skeleton size: " + deck.getTotalCardCount());
        System.out.printf("Total estimated cost: $%.2f%n", deck.getTotalCost());

        if (!deck.getWarnings().isEmpty()) {
            System.out.println("\nWARNINGS:");

            for (String warning : deck.getWarnings()) {
                System.out.println("  - " + warning);
            }
        }
    }

    private static String getBasicLandName(Color color) {
        return switch (color) {
            case WHITE -> "Plains";
            case BLUE -> "Island";
            case BLACK -> "Swamp";
            case RED -> "Mountain";
            case GREEN -> "Forest";
        };
    }
}