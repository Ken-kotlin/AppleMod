package dev.ken.applemod.items;

import dev.ken.applemod.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@SuppressWarnings("deprecation")

public class BlockPropertyCheckingItem extends Item {

    public BlockPropertyCheckingItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        // クライアント側はパス（処理はサーバー側で行う）
        if (context.getLevel().isClientSide) {
            return InteractionResult.PASS;
        }

        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        BlockState state = context.getLevel().getBlockState(pos);

        // 情報取得
        int lightLevel = state.getLightEmission(context.getLevel(), pos);
        float hardness = state.getDestroySpeed(context.getLevel(), pos);

        // 表示名（ローカライズ済み）
        String displayName = state.getBlock().getName().getString();

        // レジストリキーを安全に取得（nullチェック）
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String blockKey = key.toString();

        // ツール要否
        boolean needsTool = state.getBlock().defaultBlockState().requiresCorrectToolForDrops();
        String rightTool = needsTool ? "Tool Required" : "No Specific Tool";

        Component msg = Component.literal(
                "Block: " + displayName + " (" + blockKey + ")\n" +
                        "Light Level: " + lightLevel + "\n" +
                        "Hardness: " + hardness + "\n" +
                        "Tool: " + rightTool
        );

        context.getLevel().playSeededSound(null, pos.getX(),pos.getY(), pos.getZ(),
                ModSounds.CLAP.get(), SoundSource.BLOCKS, 1.0f, 1.0f,0);

        player.sendSystemMessage(msg);

         context.getItemInHand().hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(context.getHand()));

        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        // アイテムのホバー時のテキストを追加
        tooltip.add(Component.translatable("item.applemod.block_property_checking_item.tooltip"));
        super.appendHoverText(stack, level, tooltip, flag);
    }

}