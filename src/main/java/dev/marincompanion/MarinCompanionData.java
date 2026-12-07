package dev.marincompanion;

import java.util.Locale;

/**
 * Holds the first playable slice of Marin's companion progression.
 *
 * This class deliberately has no Minecraft client dependencies so the
 * friendship and gift rules can be tested independently of rendering.
 */
public final class MarinCompanionData {
    public enum Mood {
        HAPPY, CALM, SHY, UPSET
    }

    public enum Gift {
        COSMETICS, SWEETS, FLOWERS, FABRIC, STONE, ROTTEN_FLESH, OTHER
    }

    public record InteractionResult(int friendshipChange, String dialogue, Mood mood) {}

    private static final int MAX_FRIENDSHIP = 100;
    private int friendship;
    private Mood mood = Mood.CALM;

    public int getFriendship() {
        return friendship;
    }

    public Mood getMood() {
        return mood;
    }

    public String getFriendshipStage() {
        if (friendship >= 75) return "Best Friends";
        if (friendship >= 40) return "Good Friends";
        if (friendship >= 15) return "Getting Along";
        return "New Acquaintances";
    }

    public InteractionResult giveGift(Gift gift) {
        int change;
        String line;
        Mood nextMood;

        switch (gift) {
            case COSMETICS -> {
                change = 12;
                line = "Wait, you picked this out for me? I love it!";
                nextMood = Mood.HAPPY;
            }
            case SWEETS -> {
                change = 8;
                line = "Something sweet! You know what I like.";
                nextMood = Mood.HAPPY;
            }
            case FLOWERS -> {
                change = 7;
                line = "These are really pretty. Thanks for thinking of me!";
                nextMood = Mood.HAPPY;
            }
            case FABRIC -> {
                change = 10;
                line = "The texture is perfect. This could be great for a cosplay!";
                nextMood = Mood.HAPPY;
            }
            case STONE -> {
                change = 0;
                line = "Is this for a build? I'm not sure what I'd do with it.";
                nextMood = Mood.CALM;
            }
            case ROTTEN_FLESH -> {
                change = -5;
                line = "Uh... maybe keep that one for the zombies.";
                nextMood = Mood.UPSET;
            }
            default -> {
                change = 1;
                line = "Oh, thanks! That's thoughtful of you.";
                nextMood = Mood.CALM;
            }
        }

        friendship = Math.max(0, Math.min(MAX_FRIENDSHIP, friendship + change));
        mood = nextMood;
        return new InteractionResult(change, line, mood);
    }

    public InteractionResult talk() {
        if (friendship >= 75) {
            mood = Mood.HAPPY;
            return new InteractionResult(1,
                    "I was just thinking about what cosplay project to try next. Want to help?", mood);
        }
        if (friendship >= 40) {
            mood = Mood.HAPPY;
            return new InteractionResult(1,
                    "Hey! It's always fun hanging out and talking about creative stuff.", mood);
        }
        if (friendship >= 15) {
            mood = Mood.CALM;
            return new InteractionResult(1,
                    "Hi! Have you found anything interesting around here?", mood);
        }
        mood = Mood.SHY;
        return new InteractionResult(1,
                "Oh, hey! I'm Marin. Nice to meet you.", mood);
    }

    public void setFriendship(int value) {
        friendship = Math.max(0, Math.min(MAX_FRIENDSHIP, value));
    }

    public static Gift giftFromItemId(String itemId) {
        String id = itemId.toLowerCase(Locale.ROOT);
        if (id.contains("dye") || id.contains("armor_trim") || id.contains("leather")) return Gift.COSMETICS;
        if (id.contains("cookie") || id.contains("cake") || id.contains("sweet_berries")) return Gift.SWEETS;
        if (id.contains("flower") || id.contains("tulip") || id.contains("rose")) return Gift.FLOWERS;
        if (id.contains("wool") || id.contains("string") || id.contains("cotton")) return Gift.FABRIC;
        if (id.contains("stone") || id.contains("cobblestone")) return Gift.STONE;
        if (id.contains("rotten_flesh")) return Gift.ROTTEN_FLESH;
        return Gift.OTHER;
    }
}
