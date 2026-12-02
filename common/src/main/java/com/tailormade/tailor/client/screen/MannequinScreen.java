package com.tailormade.tailor.client.screen;

import com.tailormade.tailor.client.menu.BleachMenu;
import com.tailormade.tailor.network.payloads.ChangeMannequinPosePayload;
import com.tailormade.tailor.network.payloads.ConfirmBleachPayload;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.UUID;

import static com.tailormade.tailor.Tailormade.MODID;

public class MannequinScreen extends Screen {
    private static final ResourceLocation GUI_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/mannequin/mannequin_gui.png");
    private static final ResourceLocation BUTTON_1 =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/mannequin/mannequin_gui_btn_1.png");
    private static final ResourceLocation BUTTON_2 =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/mannequin/mannequin_gui_btn_2.png");
    private static final ResourceLocation BUTTON_3 =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/mannequin/mannequin_gui_btn_3.png");
    private static final ResourceLocation BUTTON_4 =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/mannequin/mannequin_gui_btn_4.png");
    private static final ResourceLocation BUTTON_5 =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/mannequin/mannequin_gui_btn_5.png");
    private static final ResourceLocation GUI_LABEL =
            ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/mannequin/mannequin_gui_label.png");

    private static final int GUI_W = 128;
    private static final int GUI_H = 128;
    private static final int GUI_OFFSET_X = 9;
    private static final int GUI_OFFSET_Y = 17;
    private int leftPos;
    private int topPos;

    private static final int BTN_W = 60;
    private static final int BTN_H = 20;
    private Button confirmButton;

    private UUID mannequinId;
    private int poseId;

    public MannequinScreen(UUID mannequin, int pose) {
        super(Component.translatable("gui.tailormade.mannequin"));
        this.mannequinId = mannequin;
        this.poseId = pose;
    }

    @Override
    protected void init() {
        leftPos = (width  - GUI_W) / 2;
        topPos = (height - GUI_H) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBg(g, partialTick, mouseX, mouseY);
        renderButtons(g);
    }

    private void renderButtons(GuiGraphics g) {
        int x = (this.width - GUI_W) / 2;
        int y = (this.height - GUI_H) / 2;

        if (this.poseId == 0) {
            g.blit(BUTTON_1, x, y, 0, 0, GUI_W, GUI_H, 128, 128);
        } else if (this.poseId == 1) {
            g.blit(BUTTON_2, x, y, 0, 0, GUI_W, GUI_H, 128, 128);
        } else if (this.poseId == 2) {
            g.blit(BUTTON_3, x, y, 0, 0, GUI_W, GUI_H, 128, 128);
        } else if (this.poseId == 3) {
            g.blit(BUTTON_4, x, y, 0, 0, GUI_W, GUI_H, 128, 128);
        } else if (this.poseId == 4) {
            g.blit(BUTTON_5, x, y, 0, 0, GUI_W, GUI_H, 128, 128);
        }

        g.blit(GUI_LABEL, x, y, 0, 0, GUI_W, GUI_H, 128, 128);
    }

    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - GUI_W) / 2;
        int y = (this.height - GUI_H) / 2;
        g.fill(0, 0, this.width, this.height, 0x80000000);
        g.blit(GUI_TEXTURE, x, y, 0, 0, GUI_W, GUI_H, 128, 128);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        boolean isPoseChanged = false;
        if (button == 0) {
            if (inButton1(mx, my)) {
                this.poseId = 0;
                isPoseChanged = true;
            } else if (inButton2(mx, my)) {
                this.poseId = 1;
                isPoseChanged = true;
            } else if (inButton3(mx, my)) {
                this.poseId = 2;
                isPoseChanged = true;
            } else if (inButton4(mx, my)) {
                this.poseId = 3;
                isPoseChanged = true;
            } else if (inButton5(mx, my)) {
                this.poseId = 4;
                isPoseChanged = true;
            }
        }
        if (isPoseChanged) {
            NetworkManager.sendToServer(new ChangeMannequinPosePayload(this.mannequinId, this.poseId));
            this.onClose();
        }
        return super.mouseClicked(mx, my, button);
    }

    private boolean inButton1(double mx, double my) {
        return inBox(mx, my, leftPos + 28, topPos + 30, 72, 12);
    }
    private boolean inButton2(double mx, double my) {
        return inBox(mx, my, leftPos + 28, topPos + 44, 72, 12);
    }
    private boolean inButton3(double mx, double my) {
        return inBox(mx, my, leftPos + 28, topPos + 58, 72, 12);
    }
    private boolean inButton4(double mx, double my) {
        return inBox(mx, my, leftPos + 28, topPos + 72, 72, 12);
    }
    private boolean inButton5(double mx, double my) {
        return inBox(mx, my, leftPos + 28, topPos + 86, 72, 12);
    }
    private boolean inBox(double mx, double my, int bx, int by, int w, int h) {
        return mx >= bx && mx < bx + w && my >= by && my < by + h;
    }

    @Override
    public void removed() {
        super.removed();
    }
}
