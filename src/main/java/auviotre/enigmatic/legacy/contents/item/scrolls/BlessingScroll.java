package auviotre.enigmatic.legacy.contents.item.scrolls;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.api.SubscribeConfig;
import auviotre.enigmatic.legacy.api.item.IItemHelper;
import auviotre.enigmatic.legacy.contents.item.generic.CursedCurioItem;
import auviotre.enigmatic.legacy.contents.item.rings.RedemptionRing;
import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class BlessingScroll extends CursedCurioItem {
    public static ModConfigSpec.IntValue luckyCrit;
    public static ModConfigSpec.IntValue resistance;
    public static ModConfigSpec.IntValue dodge;
    public static ModConfigSpec.DoubleValue decayFactor;

    public BlessingScroll() {
        super(IItemHelper.singleProperties().rarity(Rarity.RARE).component(EnigmaticComponents.BLESSED, true));
    }

    @SubscribeConfig
    public static void onConfig(ModConfigSpec.Builder builder, ModConfig.Type type) {
        builder.translation("item.enigmaticlegacyplus.blessing_scroll").push("blessItems.blessingScroll");
        luckyCrit = builder.defineInRange("luckyCrit", 4, 1, 4);
        resistance = builder.defineInRange("resistanceModifier", 2, 0, 4);
        dodge = builder.defineInRange("dodge", 1, 0, 4);
        decayFactor = builder.defineInRange("decayFactor", 0.1, 0.0, 0.9);
        builder.pop(2);
    }

    public static float getCritChance(LivingEntity entity) {
        double luck = entity.getAttributeValue(Attributes.LUCK);
        boolean bless = RedemptionRing.Helper.canUseRelic(entity);
        float crit = Mth.floor(Math.pow(luck * luckyCrit.get(), 1 - decayFactor.get() / 2) * 10) * 0.1F;
        return crit * (bless ? 1.25F : 1.0F);
    }

    public static float getResistance(LivingEntity entity) {
        float luck = (float) (entity.getAttributeValue(Attributes.LUCK) * resistance.get()) * 0.8F;
        int threshold = RedemptionRing.Helper.canUseRelic(entity) ? 90 : 80;
        if (luck < threshold) return luck * (1 - luck / 4 / threshold);
        return threshold - 0.25F * threshold * (float) Math.exp((1 - luck / threshold) * 0.1 / decayFactor.get());
    }

    public static float getDodge(LivingEntity entity) {
        float luck = (float) (entity.getAttributeValue(Attributes.LUCK) * dodge.get());
        float threshold = RedemptionRing.Helper.canUseRelic(entity) ? 80 : 60;
        /* former alg
         * float tp = threshold / 10;
         * float a = Mth.floor(luck / 10);
         * float b = 25 / (threshold - 5);
         * if (luck < threshold) return (1 - 0.2F * a * b) * (float) luck + b * a * (a + 1);
         */
        if (luck < threshold) return luck * (1 - luck / 4 / threshold);
        return threshold - 0.25F * threshold * (float) Math.exp((1 - luck / threshold) * 0.1 / decayFactor.get());
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        TooltipHandler.line(list);
        LocalPlayer player = Minecraft.getInstance().player;
        boolean bless = RedemptionRing.Helper.canUseRelic(player);
        if (Screen.hasShiftDown()) {
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll1", ChatFormatting.GOLD, String.format("%d%%", (int) (luckyCrit.get() * (bless ? 1.25 : 1))));
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll2", ChatFormatting.GOLD, resistance.get() + "%");
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll3", ChatFormatting.GOLD, dodge.get() + "%");
            TooltipHandler.line(list);
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll4");
            if (bless) {
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll5");
            }
        } else TooltipHandler.holdShift(list);
        if (player != null && ItemStack.isSameItemSameComponents(stack, EnigmaticHandler.getCurio(player, this))) {
            TooltipHandler.line(list);
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll6");
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll1", ChatFormatting.GOLD, String.format("%.1f%%", getCritChance(player)));
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll2", ChatFormatting.GOLD, String.format("%.1f%%", getResistance(player)));
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessingScroll3", ChatFormatting.GOLD, String.format("%.1f%%", getDodge(player)));
        }
        TooltipHandler.line(list);
        TooltipHandler.cursedOnly(list, stack);
    }

    @Mod(value = EnigmaticLegacy.MODID)
    @EventBusSubscriber(modid = EnigmaticLegacy.MODID)
    public static class Events {
        @SubscribeEvent(priority = EventPriority.LOW)
        private static void getAttack(@NotNull LivingIncomingDamageEvent event) {
            if (event.getAmount() > Float.MAX_VALUE) return;
            if (event.getSource().getEntity() instanceof Player attacker && EnigmaticHandler.hasCurio(attacker, EnigmaticItems.BLESSING_SCROLL)) {
                float rate = getCritChance(attacker) * 0.01F;
                CriticalHitEvent crit = CommonHooks.fireCriticalHit(attacker, event.getEntity(), true, 1.5F);
                if (crit.isCriticalHit()) {
                    float damageMultiplier = crit.getDamageMultiplier();
                    float intPart = (float) Math.floor(rate);
                    float frac = rate - intPart;
                    float multiplier = attacker.getRandom().nextFloat() < frac ? damageMultiplier : 1.0F;
                    for (int i = 0; RedemptionRing.Helper.canUseRelic(attacker) && i < intPart; i++)
                        multiplier *= damageMultiplier;
                    if (multiplier > 1.0F) {
                        event.setAmount(event.getAmount() * multiplier);
                    }
                }
            }
        }

        @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
        private static void getAttacked(@NotNull LivingIncomingDamageEvent event) {
            LivingEntity entity = event.getEntity();
            if (EnigmaticHandler.hasCurio(entity, EnigmaticItems.BLESSING_SCROLL)) {
                float multiplier = getDodge(entity) * 0.01F;
                if (entity.getRandom().nextFloat() < multiplier) {
                    event.setAmount(0.0F);
                    event.setCanceled(true);
                }
            }
        }

        @SubscribeEvent
        private static void getAttack(LivingDamageEvent.@NotNull Pre event) {
            LivingEntity entity = event.getEntity();
            if (EnigmaticHandler.hasCurio(entity, EnigmaticItems.BLESSING_SCROLL)) {
                float multiplier = getResistance(entity) * 0.01F;
                if (entity.getRandom().nextFloat() < multiplier) {
                    event.setNewDamage(event.getNewDamage() * (1 - multiplier));
                }
            }
        }
    }
}
