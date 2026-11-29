
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DeckGenerator {
    private static final int DEFAULT_LAND_COUNT = 40;

    public Deck generate(CardDatabase database, DeckConfig config) {
        if (database == null || config == null) {
            throw new IllegalArgumentException(
                    "Database and configuration cannot be null.");
        }

        Map<Purpose, List<Card>> selectedCards =
                new EnumMap<>(Purpose.class);

        Map<Purpose, List<Card>> candidates =
                new EnumMap<>(Purpose.class);

        Map<Purpose, Integer> candidateIndexes =
                new EnumMap<>(Purpose.class);

        for (Purpose purpose : Purpose.values()) {
            selectedCards.put(purpose, new ArrayList<>());
            candidateIndexes.put(purpose, 0);
            candidates.put(
                    purpose,
                    getEligibleCards(database, config, purpose));
        }

        Set<String> selectedNames = new HashSet<>();
        List<String> warnings = new ArrayList<>();
        double remainingBudget = config.getBudget();

        boolean madeProgress = true;

        while (madeProgress) {
            madeProgress = false;

            for (Purpose purpose : Purpose.values()) {
                int target = config.getTargetCount(purpose);
                List<Card> packageCandidates = candidates.get(purpose);
                List<Card> packageSelection = selectedCards.get(purpose);

                if (packageSelection.size() >= target) {
                    continue;
                }

                int index = candidateIndexes.get(purpose);

                while (index < packageCandidates.size()) {
                    Card candidate = packageCandidates.get(index);
                    index++;

                    if (selectedNames.contains(
                            candidate.getName().toLowerCase())) {
                        continue;
                    }

                    // Skip cards that would break the budget
                    if (candidate.getPrice() > remainingBudget) {
                        continue;
                    }

                    packageSelection.add(candidate);
                    selectedNames.add(
                            candidate.getName().toLowerCase());
                    remainingBudget -= candidate.getPrice();

                    madeProgress = true;
                    break;
                }

                candidateIndexes.put(purpose, index);
            }
        }

        // Report any packages that could not reach their requested size
        for (Purpose purpose : Purpose.values()) {
            int requested = config.getTargetCount(purpose);
            int actual = selectedCards.get(purpose).size();

            if (actual < requested) {
                warnings.add(
                        purpose + " package: requested " + requested
                                + " cards, but only selected " + actual
                                + ". Budget or eligible card availability "
                                + "may be limiting.");
            }
        }

        Map<Color, Integer> basicLands =
                generateBasicLands(config.getCommanderIdentity());

        int colorlessLands =
                config.getCommanderIdentity().isEmpty()
                        ? DEFAULT_LAND_COUNT : 0;

        return new Deck(
                selectedCards,
                basicLands,
                colorlessLands,
                warnings);
    }

    private List<Card> getEligibleCards(
            CardDatabase database,
            DeckConfig config,
            Purpose purpose) {

        List<Card> eligible = new ArrayList<>();

        for (Card card : database.getCards()) {
            // A card's color identity must be a subset of the commander's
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

        // Prefer green ramp when requested
        eligible.sort(Comparator.comparing((Card card) ->
            purpose == Purpose.RAMP && config.prefersGreenRamp() &&
            card.getColorIdentity().contains(Color.GREEN) ? 0 : 1)
            .thenComparingDouble(Card::getPrice).thenComparingInt(Card::getManaValue)
            .thenComparing(Card::getName));
        return eligible;
    }

    private Map<Color, Integer> generateBasicLands(
            Set<Color> commanderIdentity) {

        Map<Color, Integer> lands = new EnumMap<>(Color.class);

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