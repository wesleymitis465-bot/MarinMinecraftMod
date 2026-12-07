package dev.marincompanion;

/**
 * Appearance palette and outfit identifiers for Marin's future in-game model.
 *
 * The pink dip-dye palette is intentional: the long front and back hair
 * sections must transition from blonde into pink at their visible ends.
 * Renderer/model code should use these values rather than hard-coded colors.
 */
public final class MarinAppearance {
    private MarinAppearance() {}

    public enum Outfit {
        SCHOOL_UNIFORM,
        CASUAL,
        COSPLAY
    }

    public record HairPalette(
            int baseBlonde,
            int highlightBlonde,
            int shadowBlonde,
            int transitionPink,
            int tipPink
    ) {}

    public static final HairPalette HAIR = new HairPalette(
            0xF4D28C,
            0xFFE7B3,
            0xC99A55,
            0xF3A0C4,
            0xE978AE
    );

    public static final Outfit DEFAULT_OUTFIT = Outfit.SCHOOL_UNIFORM;

    /** True for every long hair section that should receive pink dip-dyed tips. */
    public static boolean hasPinkTips(String hairSection) {
        if (hairSection == null) return false;
        return switch (hairSection) {
            case "front_left", "front_right", "back_left", "back_right" -> true;
            default -> false;
        };
    }
}
