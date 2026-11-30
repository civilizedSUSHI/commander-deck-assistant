import java.util.List;
import java.util.Map;
import java.util.Locale;

public class DeckFormatter {

    public static String format(Deck deck) {
        StringBuilder output = new StringBuilder();

        output.append("========== GENERATED DECK SKELETON ==========\n");

        for (Purpose purpose : Purpose.values()) {
            List<Card> cards = deck.getCardsForPurpose(purpose);

            output.append("\n").append(purpose).append(" (").append(cards.size())
                .append("):\n");

            for (Card card : cards) {
                output.append(String.format(Locale.ROOT, "  %-30s $%.2f%n",
                    card.getName(), card.getPrice()));
            }
        }

        output.append("\nBASIC LANDS:\n");

        for (Map.Entry<Color, Integer> entry : deck.getBasicLandCounts().entrySet()) {
            if (entry.getValue() > 0) {
                output.append("  ").append(getBasicLandName(entry.getKey())).append(": ")
                    .append(entry.getValue()).append("\n");
            }
        }

        if (deck.getColorlessLandCount() > 0) {
            output.append("  Wastes: ").append(deck.getColorlessLandCount())
                .append("\n");
        }

        output.append("\n========== DECK SKELETON SUMMARY ==========\n");
        output.append("Nonland cards: ").append(deck.getNonlandCardCount()).append("\n");
        output.append("Lands: ").append(deck.getLandCount()).append("\n");
        output.append("Total skeleton size: ")
            .append(deck.getTotalCardCount()).append("\n");
        output.append(String.format(Locale.ROOT,
            "Total estimated cost: $%.2f%n", deck.getTotalCost()));

        if (!deck.getWarnings().isEmpty()) {
            output.append("\nWARNINGS:\n");

            for (String warning : deck.getWarnings()) {
                output.append("  - ").append(warning).append("\n");
            }
        }

        return output.toString();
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