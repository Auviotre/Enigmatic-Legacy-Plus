package auviotre.enigmatic.legacy.contents.item.combat;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.api.item.IItemHelper;
import auviotre.enigmatic.legacy.contents.entity.projectile.OvergrowthArrow;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticEffects;
import auviotre.enigmatic.legacy.registries.EnigmaticSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Overgrowth extends BowItem {
    private static final int DOUBLE_CLICK = 6;

    public Overgrowth() {
        super(IItemHelper.singleProperties().rarity(Rarity.RARE).durability(719).component(EnigmaticComponents.VINE_MODE, false));
    }

    public static float getPowerForTime(int tick) {
        float f = (float) tick / 27.0F;
        f = (f * f + f) / 2.0F;
        return f;
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(@NotNull ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        Boolean vine = stack.getOrDefault(EnigmaticComponents.VINE_MODE, false);
        if (Screen.hasShiftDown()) {
            if (vine) {
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthVine1");
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthVine2");
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthVine3");
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthVine4");
            } else {
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthBloom1");
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthBloom2");
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthBloom3");
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthBloom4");
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthBloom5");
            }
            TooltipHandler.line(list);
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthSwitch");
        } else TooltipHandler.holdShift(list);
        TooltipHandler.line(list);
        MutableComponent component = vine ? Component.translatable("tooltip.enigmaticlegacy.overgrowthModeV") : Component.translatable("tooltip.enigmaticlegacy.overgrowthModeB");
        TooltipHandler.line(list, "tooltip.enigmaticlegacy.overgrowthMode", ChatFormatting.GOLD, component);
        if (stack.isEnchanted()) TooltipHandler.line(list);
    }

    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int timeLeft) {
        if (!stack.getOrDefault(EnigmaticComponents.VINE_MODE, false) && !level.isClientSide()) {
            int i = this.getUseDuration(stack, entity) - timeLeft;
            float f = getPowerForTime(i);
            f = Math.min(2.0F, 1.0F + (f - 1.0F) * 0.08F);
            if (f > 1.0F) {
                List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(4.0), LivingEntity::isAlive);
                for (LivingEntity livingEntity : entities) {
                    MobEffectInstance effect = livingEntity.getEffect(EnigmaticEffects.VINE_BINDING);
                    long until = livingEntity.getPersistentData().getLong("BloomNoTarget");
                    if (livingEntity != entity && until < livingEntity.level().getGameTime() && (effect == null || effect.getDuration() < 2)) {
                        livingEntity.addEffect(new MobEffectInstance(EnigmaticEffects.VINE_BINDING, 19, 4));
                    }
                    int amplifier = Mth.floor((f - 1) * 4);
                    if (livingEntity == entity && (effect == null || amplifier > effect.getAmplifier())) {
                        livingEntity.removeEffect(EnigmaticEffects.VINE_BINDING);
                        livingEntity.addEffect(new MobEffectInstance(EnigmaticEffects.VINE_BINDING, -1, amplifier));
                    }
                }
            }
        }
    }

    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (entity instanceof Player player) {
            ItemStack projectile = player.getProjectile(stack);
            if (!projectile.isEmpty()) {
                int i = this.getUseDuration(stack, entity) - timeLeft;
                i = EventHooks.onArrowLoose(stack, level, player, i, !projectile.isEmpty());
                if (i < DOUBLE_CLICK) return;

                entity.removeEffect(EnigmaticEffects.VINE_BINDING);
                float f = getPowerForTime(i);
                if (f > 0.1F) {
                    if (stack.getOrDefault(EnigmaticComponents.VINE_MODE, false)) f = Math.min(1.0F, f);
                    else if (f > 1.0F) {
                        f = Math.min(2.0F, 1.0F + (f - 1.0F) * 0.08F);
                    }
                    List<ItemStack> list = draw(stack, projectile, player);
                    if (level instanceof ServerLevel server && !list.isEmpty()) {
                        this.shoot(server, player, player.getUsedItemHand(), stack, list, f * 3.75F, 0.6F, f >= 1.0F, null);
                    }

                    level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.9F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + f * 0.4F);
                    player.awardStat(Stats.ITEM_USED.get(this));
                    Events.LAST_CLICK.remove(player.getUUID());
                }
            }
        }
    }

    public int getEnchantmentValue() {
        return 14;
    }

    public AbstractArrow customArrow(@NotNull AbstractArrow arrow, ItemStack projectile, ItemStack bow) {
        if (projectile.is(Items.ARROW)) {
            OvergrowthArrow overgrowthArrow = new OvergrowthArrow(arrow.getX(), arrow.getY(), arrow.getZ(), arrow.level(), bow.copy());
            overgrowthArrow.setBaseDamage(arrow.getBaseDamage());
            overgrowthArrow.setCritArrow(arrow.isCritArrow());
            overgrowthArrow.setOwner(arrow.getOwner());
            overgrowthArrow.pickup = arrow.pickup;
            return overgrowthArrow;
        }
        return arrow;
    }

    @Mod(value = EnigmaticLegacy.MODID)
    @EventBusSubscriber(modid = EnigmaticLegacy.MODID)
    public static class Events {
        private static final Map<UUID, Long> LAST_CLICK = new HashMap<>();

        @SubscribeEvent
        public static void onRightClickItem(PlayerInteractEvent.@NotNull RightClickItem event) {
            Player player = event.getEntity();
            ItemStack stack = event.getItemStack();
            if (player.level().isClientSide() || !(stack.getItem() instanceof Overgrowth)) return;

            long now = player.level().getGameTime();
            Long last = LAST_CLICK.get(player.getUUID());

            if (last != null && now - last < DOUBLE_CLICK) {
                boolean mode = stack.getOrDefault(EnigmaticComponents.VINE_MODE, false);
                stack.set(EnigmaticComponents.VINE_MODE, !mode);
                player.level().playSound(null, player.blockPosition(), EnigmaticSounds.GENERIC.get(), SoundSource.PLAYERS, 0.8F, 1.2F);
                LAST_CLICK.remove(player.getUUID());
                event.setCanceled(true);
            } else LAST_CLICK.put(player.getUUID(), now);
        }

        @SubscribeEvent
        public static void onLogout(PlayerEvent.@NotNull PlayerLoggedOutEvent event) {
            LAST_CLICK.remove(event.getEntity().getUUID());
        }
    }
}
