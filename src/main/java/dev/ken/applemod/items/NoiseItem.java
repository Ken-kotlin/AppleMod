package dev.ken.applemod.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class NoiseItem extends SwordItem {
    public NoiseItem(Properties properties) {
        super(Tiers.IRON, 3, -2.4f, properties);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        // アイテムのホバー時のテキストを追加
        tooltip.add(Component.translatable("item.applemod.noise.tooltip"));
        super.appendHoverText(stack, level, tooltip, flag);
    }

}
