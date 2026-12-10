package dev.marincompanion;

import java.util.Locale;

public final class MarinCompanionData {
    public enum Mood { HAPPY, CALM, SHY, UPSET }
    public enum Activity { EXPLORE, COSPLAY, RELAX, BUILD, PHOTOSHOOT }
    public enum Gift {
        COSMETICS, SWEETS, FLOWERS, FABRIC, DIAMOND, AMETHYST, GOLD,
        BOOKS, MUSIC, FOOD, STONE, ROTTEN_FLESH, OTHER
    }
    public record InteractionResult(int friendshipChange, String dialogue, Mood mood) {}

    public static final int MAX_FRIENDSHIP = 500;
    private int friendship;
    private int talks;
    private int giftsReceived;
    private int activitiesCompleted;
    private Mood mood = Mood.CALM;

    public int getFriendship() { return friendship; }
    public Mood getMood() { return mood; }
    public int getTalks() { return talks; }
    public int getGiftsReceived() { return giftsReceived; }
    public int getActivitiesCompleted() { return activitiesCompleted; }

    public String getFriendshipStage() {
        if (friendship >= 400) return "Closest Friend";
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
        return (friendship - floor) * 100 / (ceiling - floor);
    }

    public static String preferenceFor(Gift gift) {
        return switch (gift) {
            case COSMETICS -> "Loves cosmetics and cute accessories";
            case FABRIC -> "Loves fabric and crafting supplies for cosplay";
            case SWEETS -> "Really likes sweets and desserts";
            case FLOWERS -> "Likes colorful flowers";
            case AMETHYST -> "Loves purple gems and pretty colors";
            case DIAMOND, GOLD -> "Appreciates rare and shiny materials";
            case BOOKS -> "Likes fashion, art, and crafting books";
            case MUSIC -> "Likes music and creative inspiration";
            case FOOD -> "Enjoys good food";
            case STONE -> "Not very interested in ordinary building blocks";
            case ROTTEN_FLESH -> "Definitely does not want monster drops";
            case OTHER -> "Enjoys thoughtful surprises";
        };
    }

    public InteractionResult giveGift(Gift gift) {
        giftsReceived++;
        int change;
        String line;
        Mood nextMood;
        switch (gift) {
            case COSMETICS -> { change = 18; line = "Wait, you picked this out for me? I love it!"; nextMood = Mood.HAPPY; }
            case FABRIC -> { change = 16; line = "This fabric is perfect for a cosplay project!"; nextMood = Mood.HAPPY; }
            case DIAMOND -> { change = 14; line = "Whoa, a diamond? That's so generous!"; nextMood = Mood.HAPPY; }
            case AMETHYST -> { change = 15; line = "Purple is one of my favorite colors! This is gorgeous."; nextMood = Mood.HAPPY; }
            case SWEETS -> { change = 12; line = "Something sweet! You know exactly how to cheer me up."; nextMood = Mood.HAPPY; }
            case FLOWERS -> { change = 11; line = "These are so pretty. I'm going to keep them somewhere special."; nextMood = Mood.HAPPY; }
            case GOLD -> { change = 8; line = "Gold? I could make something really cool with this."; nextMood = Mood.HAPPY; }
            case BOOKS -> { change = 13; line = "A book about art or fashion? I can't wait to look through it!"; nextMood = Mood.HAPPY; }
            case MUSIC -> { change = 12; line = "You brought me music? This is going straight onto my playlist."; nextMood = Mood.HAPPY; }
            case FOOD -> { change = 7; line = "Thanks! Exploring always makes me hungry."; nextMood = Mood.HAPPY; }
            case STONE -> { change = 1; line = "Is this for a build? I'm not sure what I'd do with it."; nextMood = Mood.CALM; }
            case ROTTEN_FLESH -> { change = -8; line = "Uh... maybe keep that one for the zombies."; nextMood = Mood.UPSET; }
            default -> { change = 3; line = "Oh, thanks! It's really thoughtful of you."; nextMood = Mood.CALM; }
        }
        friendship = clamp(friendship + change);
        mood = nextMood;
        return new InteractionResult(change, line, mood);
    }

    public InteractionResult doActivity(Activity activity) {
        activitiesCompleted++;
        int change;
        String line;
        switch (activity) {
            case EXPLORE -> {
                change = 5;
                mood = Mood.HAPPY;
                line = "That was a fun little adventure! I wonder what we'll discover next.";
            }
            case COSPLAY -> {
                change = 7;
                mood = Mood.HAPPY;
                line = "I love brainstorming cosplay ideas with you. Let's make something amazing!";
            }
            case RELAX -> {
                change = 3;
                mood = Mood.CALM;
                line = "A quiet break was nice. It's good to slow down sometimes.";
            }
            case BUILD -> {
                change = 6;
                mood = Mood.HAPPY;
                line = "Building together is so much fun! We should add more little details next.";
            }
            case PHOTOSHOOT -> {
                change = 6;
                mood = Mood.HAPPY;
                line = "That was a great photoshoot! I love getting to show off a new outfit.";
            }
            default -> {
                change = 0;
                mood = Mood.CALM;
                line = "That was nice!";
            }
        }
        friendship = clamp(friendship + change);
        return new InteractionResult(change, line, mood);
    }

    public InteractionResult talk() {
        talks++;
        addFriendship(1);
        mood = friendship >= 100 ? Mood.HAPPY : friendship >= 30 ? Mood.CALM : Mood.SHY;

        // Rotate through short, stage-appropriate lines so conversations feel less repetitive.
        String[] lines;
        if (friendship >= 400) {
            lines = new String[] {
                    "Hey! I was hoping we'd hang out today. Got any new cosplay ideas?",
                    "I found some inspiration for a new outfit. Want to hear about it?",
                    "It's nice having someone to share creative ideas with.",
                    "What should we explore today? I'm up for an adventure!"
            };
        } else if (friendship >= 300) {
            lines = new String[] {
                    "You always make adventures more fun. What should we do next?",
                    "I was just thinking about our last adventure. That was great!",
                    "Have you discovered anything interesting lately?",
                    "We should plan another creative project sometime."
            };
        } else if (friendship >= 200) {
            lines = new String[] {
                    "I'm really glad we're friends. Want to explore together?",
                    "Hey! It's good to see you again. How's your day going?",
                    "I have a few new cosplay ideas I'd love to try.",
                    "This place is pretty cool. We should look around."
            };
        } else if (friendship >= 100) {
            lines = new String[] {
                    "Hey! It's always fun hanging out and talking about creative stuff.",
                    "Have you found any cool materials for a project?",
                    "I could spend hours coming up with new outfit ideas.",
                    "Want to take a look around? Maybe we'll find something useful."
            };
        } else if (friendship >= 30) {
            lines = new String[] {
                    "Hi again! Have you found anything interesting around here?",
                    "Hey! I'm starting to recognize you. What's new?",
                    "Do you like exploring, or are you more into building?",
                    "I've been thinking about trying a new cosplay design."
            };
        } else {
            lines = new String[] {
                    "Oh, hey! I'm Marin. Nice to meet you!",
                    "Hi! Are you working on something around here?",
                    "I'm Marin. I love fashion and coming up with creative ideas.",
                    "Hey there! It's nice meeting someone new."
            };
        }
        String line = lines[(talks - 1) % lines.length];
        return new InteractionResult(1, line, mood);
    }

    public void addFriendship(int amount) { friendship = clamp(friendship + amount); }
    public void setFriendship(int value) { friendship = clamp(value); }
    public void setTalks(int value) { talks = Math.max(0, value); }
    public void setGiftsReceived(int value) { giftsReceived = Math.max(0, value); }
    public void setActivitiesCompleted(int value) { activitiesCompleted = Math.max(0, value); }
    public void setMood(Mood value) { mood = value == null ? Mood.CALM : value; }
    private static int clamp(int value) { return Math.max(0, Math.min(MAX_FRIENDSHIP, value)); }

    public static Gift giftFromItemId(String itemId) {
        String id = itemId.toLowerCase(Locale.ROOT);
        if (id.contains("rotten_flesh")) return Gift.ROTTEN_FLESH;
        if (id.contains("cookie") || id.contains("cake") || id.contains("sweet_berries") || id.contains("honey")) return Gift.SWEETS;
        if (id.contains("bread") || id.contains("apple") || id.contains("cooked")
                || id.contains("beef") || id.contains("chicken") || id.contains("porkchop")
                || id.contains("carrot") || id.contains("potato") || id.contains("melon")) return Gift.FOOD;
        if (id.contains("diamond")) return Gift.DIAMOND;
        if (id.contains("amethyst")) return Gift.AMETHYST;
        if (id.contains("gold")) return Gift.GOLD;
        if (id.contains("dye") || id.contains("armor_trim") || id.contains("leather") || id.contains("rabbit_hide")) return Gift.COSMETICS;
        if (id.contains("flower") || id.contains("tulip") || id.contains("rose") || id.contains("dandelion") || id.contains("orchid")) return Gift.FLOWERS;
        if (id.contains("wool") || id.contains("string") || id.contains("silk")) return Gift.FABRIC;
        if (id.contains("book") || id.contains("paper") || id.contains("writable")) return Gift.BOOKS;
        if (id.contains("music_disc") || id.contains("note_block") || id.contains("jukebox")) return Gift.MUSIC;
        if (id.contains("stone") || id.contains("cobblestone") || id.contains("deepslate")) return Gift.STONE;
        if (id.contains("food")) return Gift.FOOD;
        return Gift.OTHER;
    }
}
