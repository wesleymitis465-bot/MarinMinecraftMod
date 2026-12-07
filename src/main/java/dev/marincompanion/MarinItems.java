package dev.marincompanion;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class MarinItems {
    public static final ResourceKey<Item> MARIN_SPAWN_EGG_KEY =
            ResourceKey.create(Registries.ITEM, MarinCompanion.id("marin_spawn_egg"));

    public static final Item MARIN_SPAWN_EGG = register(
            MARIN_SPAWN_EGG_KEY,
            SpawnEggItem::new,
            new Item.Properties().spawnEgg(MarinEntityTypes.MARIN)
    );

    private MarinItems() {
    }

    private static Item register(
            ResourceKey<Item> key,
            java.util.function.Function<Item.Properties, Item> factory,
            Item.Properties properties
    ) {
        Item item = factory.apply(properties.setId(key));
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
                .register(tab -> tab.accept(MARIN_SPAWN_EGG));
    }
}
