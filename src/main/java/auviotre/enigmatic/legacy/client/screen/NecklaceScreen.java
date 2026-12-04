package auviotre.enigmatic.legacy.client.screen;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.contents.gui.NecklaceMenu;
import auviotre.enigmatic.legacy.contents.item.legacy.TheNecklace;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

@OnlyIn(Dist.CLIENT)
public class NecklaceScreen extends AbstractContainerScreen<NecklaceMenu> {
    public static final ResourceLocation TEXTURE = EnigmaticLegacy.location("textures/gui/the_necklace.png");

    public NecklaceScreen(NecklaceMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int clickType) {
        if (!TheNecklace.Info.get(this.menu.getNecklace()).choices().isEmpty()) {
            for (int id = 0; id < 3; id++) {
                if (this.isHovering(61, 14 + 20 * id, 122, 18, mouseX, mouseY) && this.menu.clickMenuButton(this.minecraft.player, id)) {
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, clickType);
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics, mouseX, mouseY, partialTicks);
        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    protected void renderTooltip(GuiGraphics graphics, int x, int y) {
        super.renderTooltip(graphics, x, y);
        if (this.menu.getCarried().isEmpty()) {
            for (int id = 0; id < 3; id++) {
                if (this.isHovering(61, 14 + 20 * id, 122, 18, x, y)) {
                    TheNecklace.Info info = TheNecklace.Info.get(this.menu.getNecklace());
                    List<Integer> choices = info.choices();
                    Component component = choices.isEmpty() ? Component.translatable("tooltip.enigmaticlegacy.theNecklaceEffectN") : Component.translatable("tooltip.enigmaticlegacy.theNecklaceEffect" + choices.get(id)).withStyle(ChatFormatting.GOLD);
                    graphics.renderComponentTooltip(this.font, List.of(Component.translatable( "tooltip.enigmaticlegacy.theNecklaceEffectc"), component), x, y);
                    break;
                }
            }
        }
    }

    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
        int tx = this.leftPos;
        int ty = this.topPos;
        graphics.blit(TEXTURE, tx, ty, 0, 0, this.imageWidth, this.imageHeight);
        for (int id = 0; id < 3; id++) {
            if (this.isHovering(61, 14 + 20 * id, 122, 18, mouseX, mouseY)) {
                graphics.blit(TEXTURE, tx + 61, ty + 14 + 20 * id, 0, 166, 122, 18);
                break;
            }
        }
    }
}
