# Marin Companion

A Fabric mod for Minecraft Java 26.2 that adds Marin as a summonable companion.

## Current features

- Marin entity and spawn egg, available in the Spawn Eggs creative tab
- Custom 3D model with long blonde hair, layered hair locks, and pink-tip texture support
- Follow and stay behavior, plus sit/stand commands
- Right-click interaction: talk, give gifts, or use a book to open the clickable companion menu
- Temporary synchronized wave and dance emotes, available from the chat menu, M-key menu, and commands
- Friendship stages, dialogue, mood changes, and gift reactions
- Gift preferences and a saved gift counter
- Four selectable outfit states: school uniform, casual, summer, and cosplay
- Saved friendship, talks, gifts, mood, stay/sit state, and outfit when the world is saved

## Controls

- Empty hand: talk to Marin and see friendship progress
- Book or written book: open the companion menu
- Clock: toggle follow/stay
- Stick: toggle sit/stand
- Any other item: give it as a gift
- Press **M** to open the full-screen companion controls (the key can be changed in Minecraft's Controls settings)
- Companion menu: change outfits, view friendship, and see gift preferences
- Commands: `/marin menu`, `/marin talk`, `/marin follow`, `/marin sit`, `/marin outfit`, `/marin friendship`, `/marin gifts`, `/marin status`, `/marin activity explore|cosplay|relax|build|photoshoot`, `/marin wave`, `/marin dance`, and `/marin name <name>`
- Summon command: `/summon marincompanion:marin`

## Current limitations

- The M-key companion control screen provides clickable controls and sends server commands; its visual layout and all interactions still need in-game testing.
- Four separate outfit texture atlases are selected by the renderer, alongside outfit-specific model details. Their UV alignment, colors, and final appearance still need in-game inspection.
- Follow behavior remembers the UUID of the most recent player who interacts with Marin and prioritizes that player; if they are unavailable, it falls back to the nearest player.
- The model now has subtle idle breathing/cloth movement and a seated pose; the model and interactions still need in-game visual and multiplayer testing.

## Development

- Minecraft: 26.2
- Mod loader: Fabric
- Java: 25


### Expanded companion controls
- The clickable `/marin menu` now includes direct buttons for each outfit and a status view.
- Outfit commands: `/marin outfit school`, `/marin outfit casual`, `/marin outfit summer`, `/marin outfit cosplay`.
- `/marin status` reports mood, follow/sit state, friendship, conversations, gifts, and outfit.
- `/marin friendship` reports progress toward the next friendship stage.


### Companion activities
- The menu now includes Explore, Cosplay, and Relax activities.
- Activities provide different dialogue and mood responses and earn a small amount of friendship.
- Completed activity totals are saved with Marin.
- The gift guide now lists every gift category and Marin's preference for it.
- Commands: `/marin activity explore`, `/marin activity cosplay`, and `/marin activity relax`.

- Custom name: `/marin name <name>` changes Marin's visible name (up to 32 characters).


### Companion behavior and progression
- Marin remembers the last player who interacted with her and prioritizes following that player when they are available.
- Activities include Explore, Cosplay, and Relax, each with its own dialogue and friendship reward.
- Friendship stages change Marin's dialogue; her mood, conversations, gifts, and completed activities are tracked.
- Use `/marin name <name>` to give Marin a custom visible name.

- Marin's idle and walking animations include subtle breathing, body sway, skirt movement, head tilt, and hair motion.
- `/marin wave` triggers a short synchronized wave; `/marin dance` triggers a temporary dance animation.
- New Build Together and Photoshoot activities add distinct dialogue, mood changes, and friendship progress.


### Multiplayer visual synchronization
- Marin's selected outfit is synchronized through entity data so nearby clients see outfit changes.
- Sitting and staying states are also synchronized, keeping her pose and movement behavior consistent for other players.
- These states continue to be saved with the entity when the world is saved.
