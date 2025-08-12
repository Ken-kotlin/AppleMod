package dev.ken.applemod.blocks;

import dev.ken.applemod.blocks.entity.DiamondCreatorMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DiamondCreatorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOT_OUTPUT = 0;

    private static final int XP_POINT = 9;

    private final ItemStackHandler handler = new ItemStackHandler(1){
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(getBlockPos(),getBlockState(),getBlockState(),3);
            }
        }
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
           return false;
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return stack;
        }
    };

    private LazyOptional<IItemHandler> optionalHandler = LazyOptional.empty();

    public boolean tryCreateDiamond(Player player) {
        if (level == null || level.isClientSide) return false;

        boolean creative = player.getAbilities().instabuild;

        // ★ 空きチェックは無条件（クリエでも必須）
        ItemStack cur = handler.getStackInSlot(SLOT_OUTPUT);
        boolean hasSpace = cur.isEmpty()
                || (cur.is(Items.DIAMOND) && cur.getCount() < cur.getMaxStackSize());
        if (!hasSpace) return false;

        // クリエ以外だけXPチェック＆消費
        if (!creative) {
            if (getTotalXp(player) < XP_POINT) return false;
            player.giveExperiencePoints(-XP_POINT);
        }

        // 生成
        if (cur.isEmpty()) handler.setStackInSlot(SLOT_OUTPUT, new ItemStack(Items.DIAMOND, 1));
        else { cur.grow(1); handler.setStackInSlot(SLOT_OUTPUT, cur); }

        // 演出（任意）
        level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.7f, 1.2f);
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    worldPosition.getX() + .5, worldPosition.getY() + 1, worldPosition.getZ() + .5,
                    6, .2, .2, .2, 0.0);
        }
        return true;
    }

    private int getTotalXp(Player p) {
        int lvl = p.experienceLevel;
        float prog = p.experienceProgress;
        int needed = p.getXpNeededForNextLevel();
        return Math.round(prog * needed) + xpForLevel(lvl);
    }
    private int xpForLevel(int level) {
        if (level <= 16) return level * level + 6 * level;
        if (level <= 31) return (int)(2.5 * level * level - 40.5 * level + 360);
        return (int)(4.5 * level * level - 162.5 * level + 2220);
    }




    public DiamondCreatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DIAMOND_CREATOR_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.applemod.diamond_creator");
    }


    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return optionalHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    // ① 起動/読み込み時（引数なし）
    @Override
    public void onLoad() {
        super.onLoad();
        optionalHandler = LazyOptional.of(() -> handler);
    }

    // ② 保存
    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inv", handler.serializeNBT());
    }

    // ③ 読み込み
    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Inv")) {
            handler.deserializeNBT(tag.getCompound("Inv"));
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        optionalHandler.invalidate();
    }



    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        return new DiamondCreatorMenu(pContainerId, pPlayerInventory, this);
    }
}
