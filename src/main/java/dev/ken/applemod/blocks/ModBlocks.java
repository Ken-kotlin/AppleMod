package dev.ken.applemod.blocks;




import dev.ken.applemod.Main;
import dev.ken.applemod.items.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Main.MODID);

    public static final RegistryObject<Block> LIGHT_LAMP =
            registerBlock("light_lamp", () -> new Block(Block.Properties.of().lightLevel(state -> 15)
                    .strength(2.0F, 2.0F)
                    .sound(SoundType.SHROOMLIGHT).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> JUMPING_BLOCK =
            registerBlock("jumping_block", () -> new Block(Block.Properties.of().strength(1.0F, 1.0F)
                    .sound(SoundType.STONE).requiresCorrectToolForDrops()));
public static final RegistryObject<Block> DIAMOND_CREATOR = registerBlock("diamond_creator", () -> new DiamondCreatorBlock(Block.Properties.of().strength(3.0F, 2.0F)
        .sound(SoundType.STONE).requiresCorrectToolForDrops()));
    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> blockObject = BLOCKS.register(name, block);
        registerBlockItem(name, blockObject);
        return blockObject;
    }

    private static <T extends Block> void registerBlockItem(String name, RegistryObject<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }




    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
