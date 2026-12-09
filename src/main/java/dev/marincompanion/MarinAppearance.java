package dev.marincompanion;

/** Shared appearance palette and outfit choices used by Marin's renderer. */
public final class MarinAppearance {
    private MarinAppearance() {}

    public enum Outfit {
        SCHOOL_UNIFORM,
        CASUAL,
        SUMMER,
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
            0xF4D28C, 0xFFE7B3, 0xC99A55, 0xF3A0C4, 0xE978AE
    );

    public static final Outfit DEFAULT_OUTFIT = Outfit.SCHOOL_UNIFORM;

    public static boolean hasPinkTips(String hairSection) {
        if (hairSection == null) return false;
        return switch (hairSection) {
            case "front_left", "front_right", "back_left", "back_right" -> true;
            default -> false;
        };
    }
}
