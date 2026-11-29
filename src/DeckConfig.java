import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class DeckConfig {
    private final Set<Color> commanderIdentity;
    private final double budget;
    private final Map<Purpose, Integer> packageTargets;
    private final boolean preferGreenRamp;
    private final Set<String> excludedCardNames;

    public DeckConfig(
            Set<Color> commanderIdentity,
            double budget,
            Map<Purpose, Integer> packageTargets,
            boolean preferGreenRamp,
            Set<String> excludedCardNames) {

        if (commanderIdentity == null
                || packageTargets == null
                || excludedCardNames == null) {
            throw new IllegalArgumentException(
                "Configuration attributes cannot be null.");
        }

        if (!Double.isFinite(budget) || budget < 0) {
            throw new IllegalArgumentException("Budget must be finite and nonnegative.");
        }

        // Store an independent, unmodifiable copy of the commander identity.
        this.commanderIdentity = commanderIdentity.isEmpty()
                ? Set.of()
                : Collections.unmodifiableSet(
                        EnumSet.copyOf(commanderIdentity));

        this.budget = budget;

        // Initialize every package target to zero;
        // Zero target = disabled package
        EnumMap<Purpose, Integer> targets = new EnumMap<>(Purpose.class);

        for (Purpose purpose : Purpose.values()) {
            targets.put(purpose, 0);
        }

        // Replace defaults with the requested package counts.
        for (Map.Entry<Purpose, Integer> entry
                : packageTargets.entrySet()) {

            Purpose purpose = entry.getKey();
            Integer count = entry.getValue();

            if (purpose == null || count == null || count < 0) {
                throw new IllegalArgumentException(
                    "Package targets must be nonnegative.");
            }

            targets.put(purpose, count);
        }

        this.packageTargets = Collections.unmodifiableMap(targets);

        this.preferGreenRamp = preferGreenRamp;

        // Normalize all the excluded names so matching is case-insensitive
        Set<String> exclusions = new HashSet<>();

        for (String name : excludedCardNames) {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException
                    ("Excluded card names cannot be empty.");
            }

            exclusions.add(name.trim().toLowerCase(Locale.ROOT));
        }

        this.excludedCardNames =
                Collections.unmodifiableSet(exclusions);
    }

    public Set<Color> getCommanderIdentity() {
        return commanderIdentity;
    }

    public double getBudget() {
        return budget;
    }

    public Map<Purpose, Integer> getPackageTargets() {
        return packageTargets;
    }

    public int getTargetCount(Purpose purpose) {
        return packageTargets.get(purpose);
    }

    public boolean isPurposeEnabled(Purpose purpose) {
        return getTargetCount(purpose) > 0;
    }

    public boolean prefersGreenRamp() {
        return preferGreenRamp;
    }

    public Set<String> getExcludedCardNames() {
        return excludedCardNames;
    }

    public boolean isCardExcluded(String cardName) {
        return excludedCardNames.contains(
                cardName.trim().toLowerCase(Locale.ROOT));
    }
}