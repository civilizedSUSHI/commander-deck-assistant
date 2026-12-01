import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Deck.java
 * 
 * Represents the generated Commander deck skeleton.
 *
 * Nonland cards are ogranized into Purpose "packages": groups of cards
 * selected for a particular role, such as ramp, draw, removal, or protection.
 * Each package corresponds to a Purpose. Packages have associated target counts
 * specific to that package.
 *
 * The deck stores its basic land distribution and warnings about
 * package targets (corresponding Purpose tarrgets) that could not be met.
 *
 * Selections are stored separately from the generation process (this is a pattern).
 * 
 * @author Nevan Boyle
 * 
 * @version Nov 30, 2026
 * 
 */

public class Deck {
    private final Map<Purpose, List<Card>> packageCards;
    private final Map<Color, Integer> basicLandCounts;
    private final int colorlessLandCount;
    private final List<String> warnings;

    // Creates a deck from the generator's selections
    public Deck(Map<Purpose, List<Card>> packageCards,
        Map<Color, Integer> basicLandCounts, int colorlessLandCount,
        List<String> warnings) {

        if (packageCards == null || basicLandCounts == null || warnings == null) {
            throw new IllegalArgumentException("Deck attributes cannot be null.");
        }

        if (colorlessLandCount < 0) {
            throw new IllegalArgumentException("Land count cannot be negative.");
        }

        // Copy package selections so the generated deck can't
        // accidentally be changed afterward
        EnumMap<Purpose, List<Card>> packages =
            new EnumMap<>(Purpose.class);

        for (Purpose purpose : Purpose.values()) {
            List<Card> cards = packageCards.getOrDefault(purpose, List.of());
            packages.put(purpose, List.copyOf(cards));
        }

        this.packageCards = Collections.unmodifiableMap(packages);

        // Store basic lands separately from nonlands
        EnumMap<Color, Integer> lands =
            new EnumMap<>(Color.class);

        for (Color color : Color.values()) {
            int count = basicLandCounts.getOrDefault(color, 0);

            if (count < 0) {
                throw new IllegalArgumentException
                    ("Basic land counts cannot be negative.");
            }

            lands.put(color, count);
        }

        this.basicLandCounts = Collections.unmodifiableMap(lands);
        this.colorlessLandCount = colorlessLandCount;
        this.warnings = List.copyOf(warnings);
    }

    public Map<Purpose, List<Card>> getPackageCards() {
        return packageCards;
    }

    public List<Card> getCardsForPurpose(Purpose purpose) {
        return packageCards.get(purpose);
    }

    public Map<Color, Integer> getBasicLandCounts() {
        return basicLandCounts;
    }

    public int getColorlessLandCount() {
        return colorlessLandCount;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public List<Card> getAllNonlandCards() {
        List<Card> cards = new ArrayList<>();

        for (List<Card> packageList : packageCards.values()) {
            cards.addAll(packageList);
        }

        return List.copyOf(cards);
    }

    public double getTotalCost() {
        double total = 0;

        for (Card card : getAllNonlandCards()) {
            total += card.getPrice();
        }

        return total;
    }

    public int getLandCount() {
        int total = colorlessLandCount;

        for (int count : basicLandCounts.values()) {
            total += count;
        }

        return total;
    }

    public int getNonlandCardCount() {
        return getAllNonlandCards().size();
    }

    public int getTotalCardCount() {
        return getNonlandCardCount() + getLandCount();
    }
}
