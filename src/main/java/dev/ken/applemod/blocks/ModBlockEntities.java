package dev.ken.applemod.blocks;

import dev.ken.applemod.Main;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Main.MODID);

    public static final RegistryObject<BlockEntityType<DiamondCreatorBlockEntity>> DIAMOND_CREATOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("diamond_creator",
                    () -> BlockEntityType.Builder.of(DiamondCreatorBlockEntity::new, ModBlocks.DIAMOND_CREATOR.get())
                            .build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
