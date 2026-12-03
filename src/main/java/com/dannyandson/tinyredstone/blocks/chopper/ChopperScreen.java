package com.dannyandson.tinyredstone.blocks.chopper;

import com.dannyandson.tinyredstone.TinyRedstone;
import com.dannyandson.tinyredstone.network.ModNetworkHandler;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Arrays;

@SideOnly(Side.CLIENT)
public class ChopperScreen extends GuiContainer {
    private static final ResourceLocation BG = new ResourceLocation(TinyRedstone.MODID, "textures/gui/block_chopper.png");
    private final ChopperContainer container;
    private GuiButton typeButton;

    public ChopperScreen(ChopperContainer container) {
        super(container);
        this.container = container;
        this.xSize = 184;
        this.ySize = 184;
    }

    @Override
    public void initGui() {
        super.initGui();
        typeButton = addButton(new GuiButton(0, guiLeft + xSize / 2 - 35, guiTop + 18, 70, 20, container.tile.getItemType()));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        int i = Arrays.asList(ChopperTile.TYPES).indexOf(container.tile.getItemType());
        String next = ChopperTile.TYPES[(i + 1) % ChopperTile.TYPES.length];
        container.tile.setItemType(next);
        typeButton.displayString = next;
        ModNetworkHandler.INSTANCE.sendToServer(new ChopperTypeSync(container.tile.getPos(), next));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("tile.tinyredstone.block_chopper.name"), 8, 6, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        mc.getTextureManager().bindTexture(BG);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
    }
}
