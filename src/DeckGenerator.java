import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * DeckGenerator.java
 * 
 * This class actually generates the Commander deck skeleton from the card database and
 * user configuration. The class filters eligible cards, selects cards within package
 * targets and budget constraints, and generates a basic land distribution.
 * 
 * Noteworthy is the round-robin approach used to fill up packages evenly according to
 * budgetary constraints.
 * 
 * @author Nevan Boyle
 * 
 * @version Nov 30, 2026
 * 
 */

public class DeckGenerator {
    // The generator uses a fixed 40-land skeleton every time
    private static final int DEFAULT_LAND_COUNT = 40;

    // The generate method coordinates deck generation via the following steps:
    // 1. Builds eligible candidate lists for each package based on the provided constraints
    // 2. Selects cards while respecting package targets, exclusions,
    // and the remaining budget; avoids duplicates
    // 3. Records warnings for packages that cannot reach their targets
    // 4. Generates basic lands and constructs the final Deck
    public Deck generate(CardDatabase database, DeckConfig config) {
        if (database == null || config == null) {
            throw new IllegalArgumentException("Database and configuration cannot be null.");
        }

        // Maps are keyed by Purpose so that selections, candidate lists, and
        // candidate positions can be tracked independently for each package
        Map<Purpose, List<Card>> selectedCards = new EnumMap<>(Purpose.class);

        Map<Purpose, List<Card>> candidates = new EnumMap<>(Purpose.class);

        Map<Purpose, Integer> candidateIndexes = new EnumMap<>(Purpose.class);

        // We find eligible candidates once per package instead of
        // repeatedly filtering through the database every time we want to select
        // a new card.
        for (Purpose purpose : Purpose.values()) {
            selectedCards.put(purpose, new ArrayList<>());
            candidateIndexes.put(purpose, 0);
            candidates.put(purpose, getEligibleCards(database, config, purpose));
        }

        Set<String> selectedNames = new HashSet<>();
        List<String> warnings = new ArrayList<>();
        double remainingBudget = config.getBudget();

        boolean madeProgress = true;

        // Continue making selection passes while at least one card is added,
        // effectively moving to the next package each time we add a card.
        // This round-robin approach is crucial; it allows for a substantially more even
        // budget/card distribution across packages compared to other approaches, as it
        // avoids spending all of the budget on one or a few packages while leaving
        // the other(s) with nothing in them.
        while (madeProgress) {
            madeProgress = false;

            // This selects at most one card per package per pass, preventing a package
            // from automatically using up the entire available budget
            for (Purpose purpose : Purpose.values()) {
                int target = config.getTargetCount(purpose);
                List<Card> packageCandidates = candidates.get(purpose);
                List<Card> packageSelection = selectedCards.get(purpose);

                if (packageSelection.size() >= target) {
                    continue;
                }

                int index = candidateIndexes.get(purpose);

                // Move through candidates until an eligible, affordable, unselected
                // card is found
                while (index < packageCandidates.size()) {
                    Card candidate = packageCandidates.get(index);
                    index++;

                    // Prevents the same card from being selected twice
                    if (selectedNames.contains(
                        candidate.getName().toLowerCase())) {
                        continue;
                    }

                    // Skip cards that would break the budget.
                    // Still continue; a cheaper alternative may yet exist farther down.
                    if (candidate.getPrice() > remainingBudget) {
                        continue;
                    }

                    packageSelection.add(candidate);
                    selectedNames.add(candidate.getName().toLowerCase());
                    remainingBudget -= candidate.getPrice();

                    madeProgress = true;
                    break;
                }

                candidateIndexes.put(purpose, index);
            }
        }

        // Report any packages that could not reach their requested size
        // (due to budget constraints, insufficient eligible cards, and/or exclusions)
        for (Purpose purpose : Purpose.values()) {
            int requested = config.getTargetCount(purpose);
            int actual = selectedCards.get(purpose).size();

            if (actual < requested) {
                warnings.add(purpose + " package: requested " + requested + " cards, but only selected "
                    + actual + ". Budget or eligible card availability " + "may be limiting.");
            }
        }

        Map<Color, Integer> basicLands =
                generateBasicLands(config.getCommanderIdentity());

        int colorlessLands =
                config.getCommanderIdentity().isEmpty()
                        ? DEFAULT_LAND_COUNT : 0;

        return new Deck(selectedCards, basicLands, colorlessLands, warnings);
    }

    private List<Card> getEligibleCards(CardDatabase database, DeckConfig config,
        Purpose purpose) {

        List<Card> eligible = new ArrayList<>();

        for (Card card : database.getCards()) {
            // A card's color identity has to be a subset of the commander's 
            // color identity (them's the rules)
            if (!config.getCommanderIdentity().containsAll(
                card.getColorIdentity())) {
                continue;
            }

            if (config.isCardExcluded(card.getName())) {
                continue;
            }

            if (!card.getPurposes().contains(purpose)) {
                continue;
            }

            eligible.add(card);
        }

        // Preferred cards are considered first in order to avoid unresolvable ties
        eligible.sort(Comparator.comparing((Card card) ->
            purpose == Purpose.RAMP && config.prefersGreenRamp() &&
            card.getColorIdentity().contains(Color.GREEN) ? 0 : 1)
            // Gives multicolored cards a price advantage
            // so that multicolored decks aren't just packages of monocolored cards
            .thenComparing((Card card) ->
                config.getCommanderIdentity().size() > 1 &&
                card.getColorIdentity().size() > 1 ? 0 : 1)
            .thenComparingDouble(Card::getPrice)
            .thenComparingInt(Card::getManaValue)
            .thenComparing(Card::getName));

        return eligible;
    }

    private Map<Color, Integer> generateBasicLands(
            Set<Color> commanderIdentity) {

        Map<Color, Integer> lands = new EnumMap<>(Color.class);

        // We initialize each color to zero. We do this so that the colors outside of the
        // Commander's color identity default to having zero basic lands.
        for (Color color : Color.values()) {
            lands.put(color, 0);
        }

        if (commanderIdentity.isEmpty()) {
            return lands;
        }

        int colorCount = commanderIdentity.size();
        int baseCount = DEFAULT_LAND_COUNT / colorCount;
        int remainder = DEFAULT_LAND_COUNT % colorCount;

        // Distribute lands evenly
        for (Color color : Color.values()) {
            if (commanderIdentity.contains(color)) {
                int count = baseCount;

                if (remainder > 0) {
                    count++;
                    remainder--;
                }

                lands.put(color, count);
            }
        }

        return lands;
    }
}