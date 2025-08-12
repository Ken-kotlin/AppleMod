package dev.ken.applemod;

import dev.ken.applemod.blocks.DiamondCreatorBlockEntity;
import dev.ken.applemod.blocks.entity.DiamondCreatorMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, Main.MODID); // <MenuType<?>>

    public static final RegistryObject<MenuType<DiamondCreatorMenu>> DIAMOND_CREATOR_MENU =
            MENU_TYPES.register("diamond_creator_menu", () -> IForgeMenuType.create(DiamondCreatorMenu::new)); // <MenuType<DiamondCreatorMenu>>

    public static void register(IEventBus eventBus) {
        MENU_TYPES.register(eventBus);
    }
}
