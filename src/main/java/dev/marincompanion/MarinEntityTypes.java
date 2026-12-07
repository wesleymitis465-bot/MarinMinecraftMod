package dev.marincompanion;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class MarinEntityTypes {
    public static final ResourceKey<EntityType<?>> MARIN_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, MarinCompanion.id("marin"));

    public static final EntityType<MarinEntity> MARIN = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            MARIN_KEY,
            EntityType.Builder.<MarinEntity>of(MarinEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.8F)
                    .build(MARIN_KEY)
    );

    private MarinEntityTypes() {
    }

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(MARIN, MarinEntity.createAttributes());
    }
}
