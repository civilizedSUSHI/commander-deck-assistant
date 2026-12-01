import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * DeckConfig.java
 * 
 * Stores the user's generation choices and constraints:
 * color identity, budget, purpose targets,
 * green ramp preference, and excluded cards.
 *
 * As always, collections are copied and made unmodifiable.
 * 
 * @author Nevan Boyle
 * 
 * @version Nov 30, 2026
 * 
 */

public class DeckConfig {
    private final Set<Color> commanderIdentity;
    private final double budget;
    private final Map<Purpose, Integer> packageTargets;
    private final boolean preferGreenRamp;
    private final Set<String> excludedCardNames;

    // Creates a choice configuration from user settings.
    // Missing targets are zero by default, and thus packages can be disabled without
    // requiring an entry for each individual purpose (which would be a pain).
    public DeckConfig(Set<Color> commanderIdentity, double budget,
        Map<Purpose, Integer> packageTargets, boolean preferGreenRamp,
        Set<String> excludedCardNames) {

        if (commanderIdentity == null || packageTargets == null || excludedCardNames
            == null) {
            throw new IllegalArgumentException(
                "Configuration attributes cannot be null.");
        }

        if (!Double.isFinite(budget) || budget < 0) {
            throw new IllegalArgumentException("Budget must be finite and nonnegative.");
        }

        // Store an independent, unmodifiable copy of the commander identity.
        // Again, this is so that changes to the original set won't change anything here
        // (in this case, the commander's color identity during generation).
        this.commanderIdentity = commanderIdentity.isEmpty() ? Set.of() : Collections.unmodifiableSet(
            EnumSet.copyOf(commanderIdentity));

        this.budget = budget;

        // Initialize every package target to zero; this is so that
        // packages left unspecified are predictably zero instead of being empty/blank.
        EnumMap<Purpose, Integer> targets = new EnumMap<>(Purpose.class);

        for (Purpose purpose : Purpose.values()) {
            targets.put(purpose, 0);
        }

        // Replace defaults with the requested package counts.
        for (Map.Entry<Purpose, Integer> entry : packageTargets.entrySet()) {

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

        this.excludedCardNames = Collections.unmodifiableSet(exclusions);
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

    // This checks if a package's requested target > 0 (i.e. it's enabled)
    public boolean isPurposeEnabled(Purpose purpose) {
        return getTargetCount(purpose) > 0;
    }

    public boolean prefersGreenRamp() {
        return preferGreenRamp;
    }

    public Set<String> getExcludedCardNames() {
        return excludedCardNames;
    }

    // This lets user card exclusion requests work
    // while being insensitive to whitespace and case
    public boolean isCardExcluded(String cardName) {
        return excludedCardNames.contains(
            cardName.trim().toLowerCase(Locale.ROOT));
    }
}