package auviotre.enigmatic.legacy.contents.item.legacy.necklace;

import auviotre.enigmatic.legacy.api.item.IItemHelper;
import auviotre.enigmatic.legacy.contents.item.legacy.TheNecklace;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

public class PureNecklace extends GenericNecklace {
    public PureNecklace() {
        super(IItemHelper.singleProperties().rarity(Rarity.EPIC).component(EnigmaticComponents.CURSED, true).component(EnigmaticComponents.BLESSED, true));
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        TheNecklace.Info info = TheNecklace.Info.get(stack);
        List<Integer> effects = info.effects();
        TooltipHandler.line(list);
        if (Screen.hasShiftDown()) {
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceEffects");
            for (Integer effect : effects)
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceEffect" + effect, ChatFormatting.GOLD);
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.pureNecklaceEffect", ChatFormatting.GOLD);
        } else TooltipHandler.holdShift(list);
        TooltipHandler.line(list);
        TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceLevel", ChatFormatting.GOLD, info.level());
        TooltipHandler.line(list);
        TooltipHandler.cursedOnly(list, stack);
    }
}
