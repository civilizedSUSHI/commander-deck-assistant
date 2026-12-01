import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Card.java
 * 
 * Represents a single Magic: The Gathering card and the attributes
 * used by the deck generator to evaluate and select it.
 *
 * Card objects are immutabel. Their fields cannot be reassigned.
 * 
 * @author Nevan Boyle
 * 
 * @version Nov 30, 2026
 * 
 */

public class Card{
    private final String name;
    private final Set<Color> colorIdentity;
    private final double price;
    private final boolean isPermanent;
    private final int manaValue;
    private final Set<Purpose> purposes;

    // Creates a card with its respective key attributes.
    // Defensive copies of the supplied sets prevent external modifications
    // from changing the card after construction.
    public Card(String name, Set<Color> colorIdentity, double price,
        boolean isPermanent, int manaValue, Set<Purpose> purposes) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Card name cannot be empty.");
        }
        if (colorIdentity == null || purposes == null) {
            throw new IllegalArgumentException("Card attributes cannot be null.");
        }
        if (price < 0 || manaValue < 0) {
            throw new IllegalArgumentException("Price and mana value must be nonnegative");
        }
        this.name = name;
        // Unmodifiable wrapper prevents callers from changing the card's color identity
        this.colorIdentity = colorIdentity.isEmpty() ? Set.of()
            : Collections.unmodifiableSet(EnumSet.copyOf(colorIdentity));
        this.price = price;
        this.isPermanent = isPermanent;
        this.manaValue = manaValue;
        // A card may serve multiple purposes, thus the use of a set
        this.purposes = purposes.isEmpty() ? Set.of()
            : Collections.unmodifiableSet(EnumSet.copyOf(purposes));
    }

    public String getName() {
        return name;
    }

    public Set<Color> getColorIdentity() {
        return colorIdentity;
    }

    public double getPrice() {
        return price;
    }

    public boolean isPermanent() {
        return isPermanent;
    }

    public int getManaValue() {
        return manaValue;
    }

    public Set<Purpose> getPurposes() {
        return purposes;
    }

    @Override
    public String toString() {
        return name;
    }
}

// The five Magic: The Gathering colors, abbreviated as W, U, B, R, G respectively
enum Color {
    WHITE, BLUE, BLACK, RED, GREEN
}

// Categories used to organize cards
enum Purpose {
    RAMP, DRAW, REMOVAL, PROTECTION, STAPLE
}