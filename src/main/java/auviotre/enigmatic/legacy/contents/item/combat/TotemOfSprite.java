package auviotre.enigmatic.legacy.contents.item.combat;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.api.item.IItemHelper;
import auviotre.enigmatic.legacy.contents.item.generic.CursedCurioItem;
import auviotre.enigmatic.legacy.contents.item.rings.RedemptionRing;
import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import auviotre.enigmatic.legacy.registries.EnigmaticTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

public class TotemOfSprite extends CursedCurioItem {
    public TotemOfSprite() {
        super(IItemHelper.singleProperties().rarity(Rarity.RARE).fireResistant(), true);
    }

    public static boolean checkNotEvilItem(Level level, ItemLike item) {
        if (Ingredient.of(EnigmaticTags.Items.ABYSSAL_ITEMS).test(new ItemStack(item))) return false;
        List<RecipeHolder<CraftingRecipe>> recipes = level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING);
        for (RecipeHolder<CraftingRecipe> holder : recipes) {
            CraftingRecipe recipe = holder.value();
            if (recipe.getResultItem(level.registryAccess()).is(item.asItem())) {
                if (recipe.getIngredients().stream().anyMatch(ingredient -> ingredient.test(EnigmaticItems.EVIL_ESSENCE.toStack())
                        || ingredient.test(EnigmaticItems.EVIL_INGOT.toStack()) || ingredient.test(EnigmaticItems.ABYSSAL_HEART.toStack()))) {
                    return false;
                }
            }
        }
        return true;
    }

    public static float getBetrayAmount(LivingEntity entity) {
        AtomicInteger amount = new AtomicInteger();
        Function<ItemStack, Integer> func = stack -> stack.has(EnigmaticComponents.BETRAYED) ? 1 : 0;
        for (ItemStack armor : entity.getArmorSlots()) amount.addAndGet(func.apply(armor));
        for (ItemStack hand : entity.getHandSlots()) amount.addAndGet(func.apply(hand));
        CuriosApi.getCuriosInventory(entity).ifPresent(handler -> {
            IItemHandlerModifiable curios = handler.getEquippedCurios();
            for (int i = 0; i < curios.getSlots(); i++) {
                amount.addAndGet(func.apply(curios.getStackInSlot(i)));
            }
        });
        return amount.get();
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        if (Screen.hasShiftDown()) {
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.totemofSprite1");
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.totemofSprite2", ChatFormatting.GOLD, "15%");
            TooltipHandler.line(list);
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.totemofSprite3");
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.totemofSprite4");
            if (RedemptionRing.Helper.getLevel(Minecraft.getInstance().player) > 6)
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.totemofSprite5");
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.totemofSprite6");
        } else TooltipHandler.holdShift(list);
        TooltipHandler.line(list);
        TooltipHandler.cursedOnly(list, stack);
    }

    @Mod(value = EnigmaticLegacy.MODID)
    @EventBusSubscriber(modid = EnigmaticLegacy.MODID)
    public static class Events {
        @SubscribeEvent
        private static void onAttack(@NotNull LivingIncomingDamageEvent event) {
            if (event.getAmount() >= Float.MAX_VALUE) return;
            if (event.getSource().is(Tags.DamageTypes.IS_TECHNICAL)) return;
            LivingEntity victim = event.getEntity();
            if (EnigmaticHandler.hasItem(victim, EnigmaticItems.TOTEM_OF_SPRITE) || EnigmaticHandler.hasCurio(victim, EnigmaticItems.TOTEM_OF_SPRITE)) {
                if (victim.getRandom().nextFloat() < 0.15F) event.setCanceled(true);
            }
        }

        @SubscribeEvent(priority = EventPriority.LOW)
        private static void onBetray(@NotNull LivingIncomingDamageEvent event) {
            if (event.getAmount() >= Float.MAX_VALUE) return;
            LivingEntity victim = event.getEntity();
            if (EnigmaticHandler.isTheCursedOne(victim)) {
                float amount = getBetrayAmount(victim);
                if (amount > 0) event.setAmount(event.getAmount() * (1 + 0.08F * amount));
            }
        }
    }
}
