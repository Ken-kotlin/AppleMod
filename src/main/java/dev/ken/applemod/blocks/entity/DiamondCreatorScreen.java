package dev.ken.applemod.blocks.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.ken.applemod.Main;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DiamondCreatorScreen extends AbstractContainerScreen<DiamondCreatorMenu> {

    // テクスチャ
    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(Main.MODID, "textures/gui/container/diamond_creator.png");

    // 背景（画像は 176x166 を想定）
    private static final int BG_U = 0, BG_V = 0, BG_W = 176, BG_H = 166;

    // ボタン（16x18）— 上から：未ホバー / 押下 / ホバー（UVはあなたの画像に合わせ済み）
    private static final int BTN_U = 176;
    private static final int BTN_V_NORMAL  = 0;
    private static final int BTN_V_PRESSED = 18;
    private static final int BTN_V_HOVER   = 36;
    private static final int BTN_W = 16, BTN_H = 18;

    // 「押せない時」の矢印（22x15）— 通常は背景の矢印を使用
    private static final int ARW_U = 192, ARW_V_DISABLED = 0;
    private static final int ARW_W = 22,  ARW_H = 15;

    // 画面内配置（背景の左上からの相対）
    // ボタン：赤い枠に重ねる座標（必要なら±1〜2pxで詰めてください）
    private static final int BTN_X = 49;
    private static final int BTN_Y = 37;

    // 矢印オーバーレイ（押せない時だけ貼る）
    private static final int ARW_X = 95;
    private static final int ARW_Y = 38;

    // クライアント側の見た目用コスト（実際の消費はサーバー側で判定）
    private static final int XP_COST = 9;

    private static final int COST_X = 112;
    private static final int COST_Y = 64;

    private enum BlockReason { NONE, NO_XP, OUTPUT_FULL }





    private boolean mouseDown = false;

    public DiamondCreatorScreen(DiamondCreatorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = BG_W;
        this.imageHeight = BG_H;
    }

    @Override
    protected void init() {
        super.init();
        // ボタンは自前描画。クリック処理は mouseClicked / mouseReleased で行う。
    }

    // ===== 入力 =====
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && isOverButton((int) mx, (int) my)) {
            mouseDown = true;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (button == 0) {
            boolean wasDown = mouseDown;
            mouseDown = false;
            if (wasDown && isOverButton((int) mx, (int) my) && canCreate()) {
                // ★ここを修正
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                        DiamondCreatorMenu.BUTTON_CREATE);
                return true;
            }
        }
        return super.mouseReleased(mx, my, button);
    }

    private boolean isOverButton(int mx, int my) {
        int bx = leftPos + BTN_X;
        int by = topPos + BTN_Y;
        return mx >= bx && mx < bx + BTN_W && my >= by && my < by + BTN_H;
    }

    private BlockReason getBlockReason() {
        ItemStack out = menu.getSlot(0).getItem();
        boolean hasSpace = out.isEmpty() || (out.is(Items.DIAMOND) && out.getCount() < out.getMaxStackSize());

        Player p = this.minecraft.player;
        boolean creative = p.getAbilities().instabuild;

        if (!hasSpace) return BlockReason.OUTPUT_FULL;      // ★ クリエでも優先
        if (!creative && totalXp(p) < XP_COST) return BlockReason.NO_XP;
        return BlockReason.NONE;
    }


    // ===== 可否判定（見た目用）=====
    private boolean canCreate() {
        return getBlockReason() == BlockReason.NONE;
    }

    private int totalXp(Player p) {
        int lvl = p.experienceLevel;
        float prog = p.experienceProgress;
        int need = p.getXpNeededForNextLevel();
        return Math.round(prog * need) + xpForLevel(lvl);
    }

    private int xpForLevel(int level) {
        if (level <= 16) return level * level + 6 * level;
        if (level <= 31) return (int)(2.5 * level * level - 40.5 * level + 360);
        return (int)(4.5 * level * level - 162.5 * level + 2220);
    }




    // ===== 描画 =====
    @Override
    protected void renderBg(GuiGraphics gg, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderTexture(0, TEX);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        // 背景
        gg.blit(TEX, leftPos, topPos, BG_U, BG_V, BG_W, BG_H);

        boolean disabled = !canCreate();

        // 矢印：通常は背景の絵を使い、押せない時だけ“無効”スプライトをオーバーレイ
        if (disabled) {
            gg.blit(TEX, leftPos + ARW_X, topPos + ARW_Y, ARW_U, ARW_V_DISABLED, ARW_W, ARW_H);
        }

        // ボタン（赤い枠に重ねる）
        int bx = leftPos + BTN_X;
        int by = topPos + BTN_Y;
        int v;
        if (disabled) {
            v = BTN_V_NORMAL; // 押せない時は未ホバー見た目固定（半透明にしたければ別処理）
        } else if (mouseDown && isOverButton(mouseX, mouseY)) {
            v = BTN_V_PRESSED;
        } else if (isOverButton(mouseX, mouseY)) {
            v = BTN_V_HOVER;
        } else {
            v = BTN_V_NORMAL;
        }
        gg.blit(TEX, bx, by, BTN_U, v, BTN_W, BTN_H);

    }

    protected void renderLabels(GuiGraphics gg, int mouseX, int mouseY) {
        gg.drawString(this.font, this.title, 8, 6, 0x404040, false);
        gg.drawString(this.font, this.playerInventoryTitle, 8, 72, 0x404040, false);

        BlockReason why = getBlockReason();
        if (why != BlockReason.NONE) {
            int x = 78, y = 56; // 位置は好みで調整
            switch (why) {
                case NO_XP -> gg.drawString(this.font,
                        Component.translatable("container.diamond_creator.no_xp", XP_COST),
                        x, y, 0xFF5555, true);
                case OUTPUT_FULL -> gg.drawString(this.font,
                        Component.translatable("container.diamond_creator.output_full"),
                        x, y, 0xFF5555, true);
            }
        }
    }


}