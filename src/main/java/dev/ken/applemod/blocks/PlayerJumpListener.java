package dev.ken.applemod.blocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber()
public class PlayerJumpListener {
    private static boolean wasOnGround = true;


    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null) return;

        boolean isJumping = !player.onGround() && wasOnGround && player.getDeltaMovement().y > 0;

        // 足元ブロックの座標を取得
        BlockPos below = player.blockPosition().below();
        BlockState state = player.level().getBlockState(below);
        if (state.is(ModBlocks.JUMPING_BLOCK.get())) {
            // ジャンプブーストが有効なブロックの上にいる場合

            if (isJumping) {
                // ジャンプブーストが有効な場合、プレイヤーのY軸の速度を増加させる
                // ジャンプブースト
                player.setDeltaMovement(player.getDeltaMovement().add(0, 0.5, 0));

                // パーティクル発生
                player.level().addParticle(ParticleTypes.CLOUD,
                        below.getX() + 0.5, below.getY() + 1.0, below.getZ() + 0.5,
                        0.0, 0.1, 0.0);


            }
        }
        wasOnGround = player.onGround();
    }

}