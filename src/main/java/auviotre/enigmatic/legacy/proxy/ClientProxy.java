package auviotre.enigmatic.legacy.proxy;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.api.item.ITaintable;
import auviotre.enigmatic.legacy.client.screen.PermanentDeathScreen;
import auviotre.enigmatic.legacy.contents.item.legacy.TheNecklace;
import auviotre.enigmatic.legacy.contents.item.rings.MinerRing;
import auviotre.enigmatic.legacy.contents.item.spellstones.other.SpellstoneSword;
import auviotre.enigmatic.legacy.contents.item.combat.DragonBreathBow;
import auviotre.enigmatic.legacy.contents.item.combat.Overgrowth;
import auviotre.enigmatic.legacy.registries.EnigmaticAttachments;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public class ClientProxy extends CommonProxy {
    public void clientInit() {
        try {
            ResourceLocation eldritchLocation = EnigmaticLegacy.location("eldritch_open");
            ClampedItemPropertyFunction taintedFunc = (stack, level, entity, i) -> ITaintable.isTainted(stack) ? 1.0F : 0.0F;
            ClampedItemPropertyFunction eldritchFunc = (stack, level, entity, i) -> stack.getOrDefault(EnigmaticComponents.ELDRITCH_TIMER, 0.0F);
            ItemProperties.register(EnigmaticItems.TWISTED_HEART.get(), ITaintable.LOCATION, taintedFunc);
            ItemProperties.register(EnigmaticItems.PURE_HEART.get(), ITaintable.LOCATION, taintedFunc);
            ItemProperties.register(EnigmaticItems.ABYSSAL_HEART.get(), eldritchLocation, (stack, level, entity, i) -> entity == null ? (ITaintable.isTainted(stack) ? 1.0F : 0.0F) : stack.getOrDefault(EnigmaticComponents.ELDRITCH_TIMER, 0.0F));
            ItemProperties.register(EnigmaticItems.THE_INFINITUM.get(), eldritchLocation, eldritchFunc);
            ItemProperties.register(EnigmaticItems.ELDRITCH_AMULET.get(), eldritchLocation, eldritchFunc);
            ItemProperties.register(EnigmaticItems.DESOLATION_RING.get(), eldritchLocation, eldritchFunc);
            ItemProperties.register(EnigmaticItems.VIOLENCE_SCROLL.get(), eldritchLocation, eldritchFunc);
            ItemProperties.register(EnigmaticItems.CHAOS_ELYTRA.get(), eldritchLocation, eldritchFunc);
            ItemProperties.register(EnigmaticItems.ANNIHILATING_SWORD.get(), eldritchLocation, eldritchFunc);
            ItemProperties.register(EnigmaticItems.ANNIHILATING_SWORD.get(), ResourceLocation.withDefaultNamespace("blocking"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack && entity.getUsedItemHand() == InteractionHand.OFF_HAND ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.ANNIHILATING_SWORD.get(), ResourceLocation.withDefaultNamespace("charging"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack && entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.SPELLSTONE_SWORD.get(), ResourceLocation.withDefaultNamespace("blocking"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.SPELLSTONE_SWORD.get(), ResourceLocation.withDefaultNamespace("out"), (stack, level, entity, i) ->
                    (SpellstoneSword.isResonatingWith(stack, EnigmaticItems.LOST_ENGINE) && entity != null && entity.getMainHandItem() == stack && entity.getData(EnigmaticAttachments.ENIGMATIC_DATA).getEngineHook() != null) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.SPELLSTONE_SWORD.get(), ResourceLocation.withDefaultNamespace("charged"), (stack, level, entity, i) ->
                    (SpellstoneSword.isResonatingWith(stack, EnigmaticItems.ANGEL_BLESSING) && stack.getOrDefault(EnigmaticComponents.INT, 0) > 0) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.SPELLSTONE_SWORD.get(), ResourceLocation.withDefaultNamespace("pulling"), (stack, level, entity, i) ->
                    (entity != null && SpellstoneSword.isResonatingWith(stack, EnigmaticItems.ANGEL_BLESSING) && entity.isUsingItem() && entity.getUseItem() == stack) ? (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / stack.getUseDuration(entity) : 0.0F);
            ItemProperties.register(EnigmaticItems.SPELLSTONE_SWORD.get(), EnigmaticLegacy.location("form"), (stack, level, entity, i) -> SpellstoneSword.Form.getValue(stack));
            ItemProperties.register(EnigmaticItems.MINER_RING.get(), ResourceLocation.withDefaultNamespace("on"), (stack, level, entity, i) -> MinerRing.getPoint(stack) > 0 ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.OVERGROWTH.get(), ResourceLocation.withDefaultNamespace("vine"), (stack, level, entity, i) -> stack.getOrDefault(EnigmaticComponents.VINE_MODE, false) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.OVERGROWTH.get(), ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, i) -> (entity == null || entity.getUseItem() != stack) ? 0.0F : Overgrowth.getPowerForTime(stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()));
            ItemProperties.register(EnigmaticItems.ICHOR_SPEAR.get(), ResourceLocation.withDefaultNamespace("using"), (stack, level, entity, i) -> entity != null && entity.getUseItem().equals(stack) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.DRAGON_BREATH_BOW.get(), ResourceLocation.withDefaultNamespace("pulling"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem().equals(stack) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.DRAGON_BREATH_BOW.get(), ResourceLocation.withDefaultNamespace("pull"), (stack, level, entity, i) -> (entity == null || entity.getUseItem() != stack) ? 0.0F : DragonBreathBow.getPowerForTime(stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()));
            ItemProperties.register(EnigmaticItems.ETHEREAL_FORGING_CHARM.get(), ResourceLocation.withDefaultNamespace("active"), (stack, level, entity, i) -> stack.getOrDefault(EnigmaticComponents.BOOLEAN, false) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.ETHERIUM_CORE.get(), ResourceLocation.withDefaultNamespace("active"), (stack, level, entity, i) -> stack.getOrDefault(EnigmaticComponents.BOOLEAN, false) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.SACRED_CHALICE.get(), ResourceLocation.withDefaultNamespace("filled"), (stack, level, entity, i) -> stack.getOrDefault(EnigmaticComponents.BOOLEAN, false) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.EARTH_PROMISE.get(), ResourceLocation.withDefaultNamespace("broken"), (stack, level, entity, i) -> entity instanceof Player player && player.getCooldowns().isOnCooldown(stack.getItem()) ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.ETHERIUM_SWORD.get(), ResourceLocation.withDefaultNamespace("blocking"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.INFERNAL_SHIELD.get(), ResourceLocation.withDefaultNamespace("blocking"), (stack, level, entity, i) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            ItemProperties.register(EnigmaticItems.THE_NECKLACE.get(), ResourceLocation.withDefaultNamespace("level"), (stack, level, entity, i) -> TheNecklace.Info.get(stack).level() * 0.5F);
            EnigmaticItems.SOUL_COMPASS.get().registerVariants();
            EnigmaticItems.ENIGMATIC_EYE.get().registerVariants();
        } catch (Exception exception) {
            EnigmaticLegacy.LOGGER.warn("Could not load item models.");
        }
    }

    public boolean isOperatorItemsTabEnabled() {
        return Minecraft.getInstance().options.operatorItemsTab().get();
    }

    public void displayPermanentDeathScreen() {
        if (Minecraft.getInstance().level != null) {
            boolean local = Minecraft.getInstance().isLocalServer();
            Minecraft.getInstance().level.disconnect();

            if (local) {
                Minecraft.getInstance().clearClientLevel(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
            } else {
                Minecraft.getInstance().clearClientLevel(new ProgressScreen(true));
            }
        }

        PermanentDeathScreen screen = new PermanentDeathScreen(new SelectWorldScreen(new TitleScreen()), Component.translatable("gui.enigmaticlegacy.permanent_death_screen_title"), Component.translatable("message.enigmaticlegacy.permanent_death_screen"));
        PermanentDeathScreen.active = screen;
        Minecraft.getInstance().setScreen(screen);
    }

    public String getClientUsername() {
        return Minecraft.getInstance().getUser().getName();
    }
}
