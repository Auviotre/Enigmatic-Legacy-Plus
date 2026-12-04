package auviotre.enigmatic.legacy.contents.item.potions;

import auviotre.enigmatic.legacy.api.item.IItemHelper;
import auviotre.enigmatic.legacy.contents.item.generic.BaseDrinkableItem;
import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.StringUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.List;

public class IchorCurseBottle extends BaseDrinkableItem {
    public static final FoodProperties FOOD_PROPERTIES = new FoodProperties.Builder()
            .effect(() -> new MobEffectInstance(EnigmaticEffects.ICHOR_CURSE, 9600 * 2), 1.0F)
            .effect(() -> new MobEffectInstance(EnigmaticEffects.ICHOR_CORROSION, 1200), 0.8F)
            .effect(() -> new MobEffectInstance(EnigmaticEffects.ICHOR_CORROSION, 1200), 0.4F)
            .effect(() -> new MobEffectInstance(EnigmaticEffects.ICHOR_CORROSION, 1200), 0.2F)
            .alwaysEdible().build();

    public IchorCurseBottle() {
        super(IItemHelper.singleProperties().craftRemainder(Items.GLASS_BOTTLE).food(FOOD_PROPERTIES).rarity(Rarity.RARE)
                .component(EnigmaticComponents.INT, 2)
                .component(EnigmaticComponents.CURSED, true)
                .component(EnigmaticComponents.BLESSED, true)
        );
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        MutableComponent component = Component.translatable(EnigmaticEffects.ICHOR_CURSE.get().getDescriptionId());
        list.add(Component.translatable("potion.withDuration", component, Component.literal(StringUtil.formatTickDuration(9600 * 2, context.tickRate()))).withStyle(ChatFormatting.RED));
        if (EnigmaticHandler.isTheBlessedOne(Minecraft.getInstance().player)) {
            component = Component.translatable(MobEffects.ABSORPTION.value().getDescriptionId());
            component = Component.translatable("potion.withAmplifier", component, Component.translatable("potion.potency.4"));
            list.add(Component.translatable("potion.withDuration", component, Component.literal(StringUtil.formatTickDuration(2400, context.tickRate()))).withStyle(ChatFormatting.BLUE));
        }
        TooltipHandler.line(list);
        TooltipHandler.cursedOnly(list, stack);
    }

    public int getBarWidth(ItemStack stack) {
        return 13 * (stack.getOrDefault(EnigmaticComponents.INT, 0) + 1) / 3;
    }

    public int getBarColor(ItemStack stack) {
        return 0xFF8800;
    }

    public boolean isBarVisible(ItemStack stack) {
        return stack.getOrDefault(EnigmaticComponents.INT, 0) < 2;
    }

    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof Player player) {
            ItemStack remainingItem = stack.getCraftingRemainingItem();
            player.eat(level, stack.copy());
            if (EnigmaticHandler.isTheBlessedOne(player))
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 4));

            int count = stack.getOrDefault(EnigmaticComponents.INT, 0);
            if (count <= 0) {
                if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
                stack.consume(1, player);
                if (!player.hasInfiniteMaterials()) {
                    if (stack.isEmpty()) return remainingItem;
                    player.getInventory().add(remainingItem);
                }
            } else if (!player.hasInfiniteMaterials()) stack.set(EnigmaticComponents.INT, Math.max(0, count - 1));
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        entity.gameEvent(GameEvent.DRINK);
        return stack;
    }

    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
