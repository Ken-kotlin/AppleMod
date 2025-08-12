package dev.ken.applemod;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Rarity;

public final class ModRarities {
    private ModRarities() {}

    public static final Rarity COMMON    = Rarity.create("common",    ChatFormatting.DARK_AQUA); // #5F9EA0の近似
    public static final Rarity UNCOMMON  = Rarity.create("uncommon",  ChatFormatting.GREEN);
    public static final Rarity RARE      = Rarity.create("rare",      ChatFormatting.BLUE);
    public static final Rarity EPIC      = Rarity.create("epic",      ChatFormatting.DARK_PURPLE);
    public static final Rarity LEGENDARY = Rarity.create("legendary", ChatFormatting.GOLD);
    public static final Rarity ULTIMATE  = Rarity.create("ultimate",  ChatFormatting.RED); // #FF5555の近似
}
