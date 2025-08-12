package dev.ken.applemod;

import dev.ken.applemod.blocks.ModBlocks;
import dev.ken.applemod.items.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Main.MODID);

    public static final RegistryObject<CreativeModeTab> APPLEMOD_TAB =
            CREATIVE_MODE_TABS.register("applemod_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.applemod_tab"))
                    .icon(() -> ModItems.Coin.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.NOISE.get());
                        output.accept(ModItems.NEPTUNE_SPEAR.get());
                        output.accept(ModItems.Coin.get());
                        output.accept(ModItems.APPLE_PIE.get());
                        output.accept(ModBlocks.LIGHT_LAMP.get());
                        output.accept(ModBlocks.JUMPING_BLOCK.get());
                        output.accept(ModBlocks.DIAMOND_CREATOR.get());
                        output.accept(ModItems.MUSIC_DISC_DAY_BREAK_FRONTLINE.get());
                        output.accept(ModItems.RUNO_SPAWN_EGG.get());
                    })
                    .build());
    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
