package dev.ken.applemod.entities;

import dev.ken.applemod.Main;
import dev.ken.applemod.entities.custom.RunoEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Main.MODID); // <EntityType>



    public static final RegistryObject<EntityType<RunoEntity>> RUNO = ENTITY_TYPES.register("runo", () -> EntityType.Builder
            .of(RunoEntity::new, MobCategory.CREATURE)
            .sized(0.6f, 1.4f)
            .build("runo")); // <EntityType>>




    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
