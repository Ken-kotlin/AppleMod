package dev.ken.applemod.items;

import dev.ken.applemod.Main;
import dev.ken.applemod.ModRarities;
import dev.ken.applemod.ModSounds;
import dev.ken.applemod.entities.ModEntities;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@SuppressWarnings("deprecation")
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Main.MODID);

    public static final RegistryObject<Item> Coin =
            ITEMS.register("coin", () -> new BlockPropertyCheckingItem(new Item.Properties().durability(100)));
    public static final RegistryObject<Item> APPLE_PIE =
            ITEMS.register("apple_pie", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(8) // 食べ物の栄養値
                    .saturationMod(0.3f) // 満腹度の回復量
                    .build()))); // スタック可能数
    public static final RegistryObject<Item> NOISE =
            ITEMS.register("noise", () -> new NoiseItem(new Item.Properties().durability(500).rarity(Rarity.EPIC))); // スタック不可
    public static final RegistryObject<Item> NEPTUNE_SPEAR =
            ITEMS.register("neptune_spear", () -> new SwordItem(Tiers.DIAMOND, 3, -2.4f, new Item.Properties().rarity(ModRarities.LEGENDARY).durability(1000)));


    public static final RegistryObject<Item> MUSIC_DISC_DAY_BREAK_FRONTLINE = ITEMS.register("music_disc_day_break_frontline",
            () -> new RecordItem(15, // comparator出力用のランク（0〜15）
                    ModSounds.DAY_BREAK_FRONTLINE.get(),
                    new Item.Properties().stacksTo(1).rarity(Rarity.RARE),
                    3400)); // 再生tick数（3分35秒 = 215秒 × 20 = 4300ぐらい？）
    public static final RegistryObject<Item> RUNO_SPAWN_EGG = ITEMS.register("runo_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.RUNO, 0xA0522D, 0x32CD32, new Item.Properties()));


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
