package dev.marincompanion;

import java.util.Locale;

public final class MarinCompanionData {
    public enum Mood { HAPPY, CALM, SHY, UPSET }
    public enum Gift { COSMETICS, SWEETS, FLOWERS, FABRIC, DIAMOND, AMETHYST, GOLD, STONE, ROTTEN_FLESH, OTHER }
    public record InteractionResult(int friendshipChange, String dialogue, Mood mood) {}

    public static final int MAX_FRIENDSHIP = 500;
    private int friendship;
    private Mood mood = Mood.CALM;
    private int talks;

    public int getFriendship() { return friendship; }
    public Mood getMood() { return mood; }
    public int getTalks() { return talks; }

    public String getFriendshipStage() {
        if (friendship >= 400) return "Girlfriend";
        if (friendship >= 300) return "Best Friend";
        if (friendship >= 200) return "Close Friend";
        if (friendship >= 100) return "Friend";
        if (friendship >= 30) return "Acquaintance";
        return "Stranger";
    }

    public int getProgressToNextStage() {
        int floor = friendship >= 400 ? 400 : friendship >= 300 ? 300 :
                friendship >= 200 ? 200 : friendship >= 100 ? 100 : friendship >= 30 ? 30 : 0;
        int ceiling = friendship >= 400 ? MAX_FRIENDSHIP : friendship >= 300 ? 400 :
                friendship >= 200 ? 300 : friendship >= 100 ? 200 : friendship >= 30 ? 100 : 30;
        return ceiling == floor ? 100 : (friendship - floor) * 100 / (ceiling - floor);
    }

    public InteractionResult giveGift(Gift gift) {
        int change;
        String line;
        Mood nextMood;
        switch (gift) {
            case COSMETICS -> { change = 18; line = "Wait, you picked this out for me? I love it!"; nextMood = Mood.HAPPY; }
            case FABRIC -> { change = 16; line = "This fabric is perfect for a cosplay project!"; nextMood = Mood.HAPPY; }
            case DIAMOND -> { change = 14; line = "Whoa, a diamond? That's so generous!"; nextMood = Mood.HAPPY; }
            case AMETHYST -> { change = 12; line = "The color is gorgeous. I could use this for inspiration!"; nextMood = Mood.HAPPY; }
            case SWEETS -> { change = 10; line = "Something sweet! You know what I like."; nextMood = Mood.HAPPY; }
            case FLOWERS -> { change = 9; line = "These are really pretty. Thanks for thinking of me!"; nextMood = Mood.HAPPY; }
            case GOLD -> { change = 7; line = "Gold? Thanks! I can probably make something cool with this."; nextMood = Mood.HAPPY; }
            case STONE -> { change = 1; line = "Is this for a build? I'm not sure what I'd do with it."; nextMood = Mood.CALM; }
            case ROTTEN_FLESH -> { change = -8; line = "Uh... maybe keep that one for the zombies."; nextMood = Mood.UPSET; }
            default -> { change = 2; line = "Oh, thanks! That's thoughtful of you."; nextMood = Mood.CALM; }
        }
        friendship = clamp(friendship + change);
        mood = nextMood;
        return new InteractionResult(change, line, mood);
    }

    public InteractionResult talk() {
        talks++;
        // A successful conversation should award the +1 shown in the dialogue result.
        addFriendship(1);
        mood = friendship >= 100 ? Mood.HAPPY : friendship >= 30 ? Mood.CALM : Mood.SHY;
        String line;
        if (friendship >= 400) line = "Hey! I was hoping we'd hang out today. Got any new cosplay ideas?";
        else if (friendship >= 300) line = "You always make adventures more fun. What should we do next?";
        else if (friendship >= 200) line = "I'm really glad we're friends. Want to explore together?";
        else if (friendship >= 100) line = "Hey! It's always fun hanging out and talking about creative stuff.";
        else if (friendship >= 30) line = "Hi again! Have you found anything interesting around here?";
        else line = "Oh, hey! I'm Marin. Nice to meet you!";
        return new InteractionResult(1, line, mood);
    }

    public void addFriendship(int amount) { friendship = clamp(friendship + amount); }
    public void setFriendship(int value) { friendship = clamp(value); }
    public void setTalks(int value) { talks = Math.max(0, value); }
    public void setMood(Mood value) { mood = value == null ? Mood.CALM : value; }
    private static int clamp(int value) { return Math.max(0, Math.min(MAX_FRIENDSHIP, value)); }

    public static Gift giftFromItemId(String itemId) {
        String id = itemId.toLowerCase(Locale.ROOT);
        if (id.contains("diamond")) return Gift.DIAMOND;
        if (id.contains("amethyst")) return Gift.AMETHYST;
        if (id.contains("gold") || id.contains("gold_ingot")) return Gift.GOLD;
        if (id.contains("dye") || id.contains("armor_trim") || id.contains("leather")) return Gift.COSMETICS;
        if (id.contains("cookie") || id.contains("cake") || id.contains("sweet_berries")) return Gift.SWEETS;
        if (id.contains("flower") || id.contains("tulip") || id.contains("rose") || id.contains("dandelion")) return Gift.FLOWERS;
        if (id.contains("wool") || id.contains("string")) return Gift.FABRIC;
        if (id.contains("stone") || id.contains("cobblestone")) return Gift.STONE;
        if (id.contains("rotten_flesh")) return Gift.ROTTEN_FLESH;
        return Gift.OTHER;
    }
}
