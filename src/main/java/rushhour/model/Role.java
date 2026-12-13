package rushhour.model;

/** What a vehicle is for: a neutral obstacle or one of the two hero cars. */
public enum Role {
    /** Ordinary obstacle. */
    NEUTRAL,
    /** The human player's target car. */
    HERO_A,
    /** The machine player's target car. */
    HERO_B;

    /** @return true for HERO_A and HERO_B */
    public boolean isHero() {
        return this != NEUTRAL;
    }

    /**
     * The other player.
     *
     * @return HERO_B for HERO_A and the other way round
     * @throws IllegalStateException when called on NEUTRAL
     */
    public Role opponent() {
        if (this == HERO_A) {
            return HERO_B;
        }
        if (this == HERO_B) {
            return HERO_A;
        }
        throw new IllegalStateException("A neutral vehicle has no opponent");
    }

    /**
     * Converts text like "A", "hero_b", "N" into a Role.
     *
     * @param text the text to read
     * @return the matching role
     * @throws IllegalArgumentException if the text is not recognised
     */
    public static Role parse(String text) {
        if (text != null) {
            switch (text.trim().toLowerCase()) {
                case "a": case "hero_a": case "heroa": return HERO_A;
                case "b": case "hero_b": case "herob": return HERO_B;
                case "n": case "neutral": return NEUTRAL;
                default: break;
            }
        }
        throw new IllegalArgumentException("Role must be A, B or N, got: " + text);
    }
}
