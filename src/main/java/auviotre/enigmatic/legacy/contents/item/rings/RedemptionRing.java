package auviotre.enigmatic.legacy.contents.item.rings;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.api.SubscribeConfig;
import auviotre.enigmatic.legacy.api.item.IItemHelper;
import auviotre.enigmatic.legacy.contents.attachement.EnigmaticData;
import auviotre.enigmatic.legacy.contents.item.generic.BaseCurioItem;
import auviotre.enigmatic.legacy.contents.item.legacy.TheNecklace;
import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticAttachments;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

public class RedemptionRing extends BaseCurioItem {
    public static ModConfigSpec.IntValue damageMultiplier;
    public static ModConfigSpec.IntValue attackMultiplier;
    public static ModConfigSpec.IntValue regenerationSpeed;
    public static ModConfigSpec.IntValue lootingBonus;
    public static ModConfigSpec.IntValue fortuneBonus;
    public static ModConfigSpec.BooleanValue enableSpecialDrops;
    public static ModConfigSpec.BooleanValue uniqueLegacy;

    public RedemptionRing() {
        super(IItemHelper.singleProperties().rarity(Rarity.EPIC).fireResistant()
                .component(EnigmaticComponents.BLESSED, true)
                .component(EnigmaticComponents.REDEMPTION_LEVEL, 0)
                .component(EnigmaticComponents.REDEMPTION_THRESHOLD, Long.MAX_VALUE)
                .component(EnigmaticComponents.REDEMPTION_TIMER, 0L)
        );
    }

    @SubscribeConfig
    public static void onConfig(ModConfigSpec.Builder builder, ModConfig.Type type) {
        builder.translation("item.enigmaticlegacyplus.redemption_ring").push("blessItems.redemptionRing");
        damageMultiplier = builder.defineInRange("damageMultiplier", 25, 0, 100);
        attackMultiplier = builder.defineInRange("attackMultiplier", 20, 0, 100);
        regenerationSpeed = builder.defineInRange("regenerationSpeed", 20, 5, 100);
        lootingBonus = builder.defineInRange("lootingBonusAlt", 1, 0, 8);
        fortuneBonus = builder.defineInRange("fortuneBonusAlt", 1, 0, 8);
        enableSpecialDrops = builder.define("enableSpecialDrops", true);
        uniqueLegacy = builder.define("uniqueLegacy", true);
        builder.pop(2);
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        TooltipHandler.line(list);
        if (Screen.hasShiftDown()) {
            LocalPlayer player = Minecraft.getInstance().player;
            int level = Helper.getLevel(player, stack);
            RandomSource random = RandomSource.create();
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRing1");
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRing2");
            if (level > 0)
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingBless1", ChatFormatting.GOLD, Helper.getDamageResistance(player, stack) + "%");
            else
                TooltipHandler.obscure(list, "tooltip.enigmaticlegacy.redemptionRingBless1", random, ChatFormatting.GOLD, "100%");
            if (level > 1) {
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingBless2", ChatFormatting.GOLD, Helper.getDamageBoost(player, stack) + "%");
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingBless3");
            } else {
                TooltipHandler.obscure(list, "tooltip.enigmaticlegacy.redemptionRingBless2", random, ChatFormatting.GOLD, "0%");
                TooltipHandler.obscure(list, "tooltip.enigmaticlegacy.redemptionRingBless3", random);
            }
            if (level > 2) {
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingBless4", ChatFormatting.GOLD, Helper.getBonus(player, stack, lootingBonus.get()));
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingBless5", ChatFormatting.GOLD, Helper.getBonus(player, stack, fortuneBonus.get()));
            } else {
                TooltipHandler.obscure(list, "tooltip.enigmaticlegacy.redemptionRingBless4", random, ChatFormatting.GOLD, 0);
                TooltipHandler.obscure(list, "tooltip.enigmaticlegacy.redemptionRingBless5", random, ChatFormatting.GOLD, 0);
            }
            if (enableSpecialDrops.get()) {
                if (level > 3) TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingBless6");
                else TooltipHandler.obscure(list, "tooltip.enigmaticlegacy.redemptionRingBless6", random);
            }
            if (uniqueLegacy.get()) {
                if (level > 4) TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingBless7");
                else TooltipHandler.obscure(list, "tooltip.enigmaticlegacy.redemptionRingBless7", random);
            }
            if (flag.isAdvanced()) {
                TooltipHandler.line(list);
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.blessLevel", ChatFormatting.DARK_GRAY, level);
            }
        } else {
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingLore1");
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingLore2");
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.redemptionRingLore3");
            TooltipHandler.line(list);
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.eternallyBound1");
            if (EnigmaticHandler.canUnequipBoundRelics(Minecraft.getInstance().player)) {
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.eternallyBound2_creative");
            } else TooltipHandler.line(list, "tooltip.enigmaticlegacy.eternallyBound2");
            TooltipHandler.line(list);
            TooltipHandler.holdShift(list);
        }
    }

    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity entity = context.entity();
        int level = Helper.getLevel(entity, stack);
        if (level > 1 && entity.tickCount % regenerationSpeed.get() == 0 && entity.getHealth() < entity.getMaxHealth() * 0.9F) {
            float delta = entity.getMaxHealth() * 0.9F - entity.getHealth();
            entity.heal(Math.max(delta / 20.0F * Helper.getRegenerationModifier(entity, stack), 0.5F));
        }
        long threshold = stack.getOrDefault(EnigmaticComponents.REDEMPTION_THRESHOLD, Long.MAX_VALUE);
        if (entity.tickCount % 20 == 0 && level >= 0 && level < 6 && threshold != Long.MAX_VALUE) {
            long timer = stack.getOrDefault(EnigmaticComponents.REDEMPTION_TIMER, 0L);
            timer += 1;
            if (timer > threshold) {
                timer = 0L;
                stack.set(EnigmaticComponents.REDEMPTION_LEVEL, level + 1);
                stack.set(EnigmaticComponents.REDEMPTION_THRESHOLD, Mth.lfloor(threshold * 1.2));
            }
            stack.set(EnigmaticComponents.REDEMPTION_TIMER, timer);
        }
    }

    public boolean canEquip(SlotContext context, ItemStack stack) {
        return !EnigmaticHandler.isTheCursedOne(context.entity()) && super.canEquip(context, stack);
    }

    public boolean canUnequip(@NotNull SlotContext context, ItemStack stack) {
        if (context.entity() instanceof Player player && EnigmaticHandler.canUnequipBoundRelics(player))
            return super.canUnequip(context, stack);
        return false;
    }

    public int getLootingLevel(SlotContext context, @Nullable LootContext lootContext, ItemStack stack) {
        return super.getLootingLevel(context, lootContext, stack) + Helper.getBonus(context.entity(), stack, lootingBonus.get());
    }

    public int getFortuneLevel(SlotContext context, LootContext lootContext, ItemStack stack) {
        return super.getFortuneLevel(context, lootContext, stack) + Helper.getBonus(context.entity(), stack, fortuneBonus.get());
    }

    public interface Helper {
        float[] BLESS_PROGRESSES = {0.0F, 10.0F, 25.0F, 45.0F, 75.0F, 99.0F, 200F};
        long[] BLESS_DURATION = {5, 10, 20, 40, 60, 90, 600};

        static int getLevel(LivingEntity entity, ItemStack stack) {
            int level = Math.clamp(stack.getOrDefault(EnigmaticComponents.REDEMPTION_LEVEL, 0), 0, 6);
            if (entity == null) return level;
            ItemStack necklace = EnigmaticHandler.getCurio(entity, EnigmaticItems.PURE_NECKLACE);
            if (!necklace.isEmpty() && TheNecklace.Info.get(necklace).level() == 4) level++;
            return level;
        }

        static int getLevel(LivingEntity entity) {
            if (!EnigmaticHandler.isTheBlessedOne(entity)) return 0;
            ItemStack curio = EnigmaticHandler.getCurio(entity, EnigmaticItems.REDEMPTION_RING);
            return curio.isEmpty() ? 0 : getLevel(entity, curio);
        }

        static boolean canUseRelic(LivingEntity entity) {
            return getLevel(entity) > 4;
        }

        static int getPossibleLevel(LivingEntity entity) {
            if (!(entity instanceof Player player)) return 0;
            double suffering = EnigmaticHandler.getSufferingFraction(player) * 100;
            EnigmaticData data = entity.getData(EnigmaticAttachments.ENIGMATIC_DATA);
            long time = data.getTimeWithCurses() / 1200L;
            int level = 0;
            while (suffering >= BLESS_PROGRESSES[level] && time >= BLESS_DURATION[level]) level++;
            return level;
        }

        static int getDamageResistance(LivingEntity entity, ItemStack stack) {
            if (getLevel(entity, stack) > 6) return 100 - damageMultiplier.get() / 5 * 8;
            return 100 - damageMultiplier.get() * Math.clamp(getLevel(entity, stack), 0, 5) / 5;
        }

        static int getDamageBoost(LivingEntity entity, ItemStack stack) {
            if (getLevel(entity, stack) > 6) return attackMultiplier.get() * 2;
            return attackMultiplier.get() * Math.clamp(getLevel(entity, stack) - 1, 0, 4) / 4;
        }

        static float getRegenerationModifier(LivingEntity entity, ItemStack stack) {
            int level = getLevel(entity, stack);
            if (level > 6) return 1.6F;
            if (level > 1) return Math.min(0.25F * (level - 1), 1.25F);
            return 0;
        }

        static int getBonus(LivingEntity entity, ItemStack stack, int base) {
            int level = getLevel(entity, stack);
            if (level > 6) return base + 1;
            if (level > 4) return base;
            if (level > 2) return (base + 1) / 2;
            return 0;
        }
    }

    @Mod(value = EnigmaticLegacy.MODID)
    @EventBusSubscriber(modid = EnigmaticLegacy.MODID)
    public static class Events {
        @SubscribeEvent
        private static void onTick(EntityTickEvent.@NotNull Pre event) {
            if (event.getEntity() instanceof Player player) {
                CompoundTag data = EnigmaticHandler.getPersistedData(player);
                data.putBoolean("RedemptionBearing", EnigmaticHandler.hasCurio(player, EnigmaticItems.REDEMPTION_RING));
            }
        }

        @SubscribeEvent
        private static void onKnockback(@NotNull LivingKnockBackEvent event) {
            if (EnigmaticHandler.isTheBlessedOne(event.getEntity()) && Helper.getLevel(event.getEntity()) > 0) {
                event.setStrength(event.getStrength() * 0.95F);
            }
        }


        @SubscribeEvent
        private static void onDamageIncoming(@NotNull LivingIncomingDamageEvent event) {
            if (event.getAmount() >= Float.MAX_VALUE) return;
            LivingEntity victim = event.getEntity();
            if (EnigmaticHandler.isTheBlessedOne(victim) && Helper.getLevel(victim) > 0) {
                ItemStack curio = EnigmaticHandler.getCurio(victim, EnigmaticItems.REDEMPTION_RING);
                float multiplier = 0.01F * (curio.isEmpty() ? 100 : Helper.getDamageResistance(victim, curio));
                event.setAmount(event.getAmount() * multiplier);
            }

            if (event.getSource().getEntity() instanceof LivingEntity attacker) {
                if (EnigmaticHandler.isTheBlessedOne(attacker) && Helper.getLevel(attacker) > 1) {
                    ItemStack curio = EnigmaticHandler.getCurio(attacker, EnigmaticItems.REDEMPTION_RING);
                    float multiplier = 1 + 0.01F * (curio.isEmpty() ? 0 : Helper.getDamageBoost(attacker, curio));
                    event.setAmount(event.getAmount() * multiplier);
                }
            }
        }
    }
}
