package dev.ken.applemod.blocks.entity;

import dev.ken.applemod.ModMenus;
import dev.ken.applemod.blocks.DiamondCreatorBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class DiamondCreatorMenu extends AbstractContainerMenu {

    public static final int BUTTON_CREATE = 0;

    public DiamondCreatorBlockEntity be;

    private static final int SLOT_OUTPUT_X = 129;
    private static final int SLOT_OUTPUT_Y = 38;

    // 0: 出力スロット（取り出しのみ可）
    public DiamondCreatorMenu(int id, Inventory playerInv, DiamondCreatorBlockEntity be) {
        super(ModMenus.DIAMOND_CREATOR_MENU.get(), id);
        this.be = be;

        // 出力スロット（isItemValid=false なので挿入不可）
        var handler = be.getCapability(ForgeCapabilities.ITEM_HANDLER, null)
                .orElseThrow(() -> new IllegalStateException("Item handler missing"));

        this.addSlot(new SlotItemHandler(handler, DiamondCreatorBlockEntity.SLOT_OUTPUT, SLOT_OUTPUT_X, SLOT_OUTPUT_Y) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });

        // プレイヤーインベントリ
        int startX = 8, startY = 84;
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, startX + col * 18, startY + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col, startX + col * 18, startY + 58));
        }
    }

    // こちらはクライアント側のコンストラクタ（BlockEntityをデータから取得する版）も別途用意してください
    public DiamondCreatorMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
        this(id, playerInv,
                (DiamondCreatorBlockEntity) Objects.requireNonNull(playerInv.player.level()
                        .getBlockEntity(buf.readBlockPos())));
    }


    @Override public boolean stillValid(Player player) {
        return this.be != null && player.distanceToSqr(Vec3.atCenterOf(be.getBlockPos())) <= 64.0;
    }

    // ★ Screen から呼ばれると、自動でサーバーへ packet が飛び、サーバー側でこのメソッドが呼ばれる
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == BUTTON_CREATE) {
            return be.tryCreateDiamond(player); // サーバー側でXP消費＆生成
        }
        return false;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) return empty;

        ItemStack stack = slot.getItem();   // ← null にならない前提
        ItemStack copy  = stack.copy();

        int beSlots = 1;          // 出力スロット数
        int playerStart = beSlots;
        int playerEnd   = playerStart + 36; // 27 + 9

        if (index == 0) {
            // BE出力 → プレイヤー
            if (!this.moveItemStackTo(stack, playerStart, playerEnd, true)) return empty;
        } else {
            // プレイヤー → BE は挿入不可なのでそのまま
            return empty;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();

        return copy;
    }
}
