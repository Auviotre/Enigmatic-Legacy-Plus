package auviotre.enigmatic.legacy.contents.item.legacy.necklace;

import auviotre.enigmatic.legacy.api.item.IItemHelper;
import auviotre.enigmatic.legacy.contents.attachement.EnigmaticData;
import auviotre.enigmatic.legacy.contents.item.generic.BaseCurioItem;
import auviotre.enigmatic.legacy.contents.item.legacy.TheNecklace;
import auviotre.enigmatic.legacy.registries.EnigmaticAttachments;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

import java.util.Map;
import java.util.function.Supplier;

public abstract class GenericNecklace extends BaseCurioItem {
    public record Recipe(ItemLike material, Supplier<? extends GenericNecklace> necklace) {
        public GenericNecklace create() { return necklace.get(); }
    }
    private static final Map<Item, Recipe> REGISTRY = new Object2ObjectOpenHashMap<>();

    public static void register(Item heart, ItemLike material, Supplier<? extends GenericNecklace> necklace) {
        if (REGISTRY.putIfAbsent(heart, new Recipe(material, necklace)) != null) {
            throw new IllegalStateException("Duplicate heart registration: " + heart);
        }
    }

    public static @Nullable Recipe recipeOf(@Nullable Item heart) {
        return heart == null ? null : REGISTRY.get(heart);
    }

    public static boolean isHeart(Item item) {
        return REGISTRY.containsKey(item);
    }

    public static @Nullable ItemLike materialOf(@Nullable Item heart) {
        Recipe r = recipeOf(heart);
        return r == null ? null : r.material();
    }

    public static @Nullable GenericNecklace necklaceOf(@Nullable Item heart) {
        Recipe r = recipeOf(heart);
        return r == null ? null : r.create();
    }

    public GenericNecklace(@NotNull Properties properties) {
        super(properties.fireResistant().component(EnigmaticComponents.NECKLACE_INFO, TheNecklace.Info.RESULT));
    }

    public void curioTick(@NotNull SlotContext context, ItemStack stack) {
        LivingEntity entity = context.entity();
        TheNecklace.Info info = TheNecklace.Info.get(stack);
        if (entity.level().isClientSide) return;
        if (info.effects().contains(1)) {
            EnigmaticData data = entity.getData(EnigmaticAttachments.ENIGMATIC_DATA);
            if (entity.tickCount % 2 == 0 && data.getNecklaceTick() < 600)
                data.setNecklaceTick(data.getNecklaceTick() + 1);
            if (data.getNecklaceTick() >= 600 && (entity.getRemainingFireTicks() > 0 || entity.getTicksFrozen() > 0))
                data.setNecklaceTick(-100);
            if (data.getNecklaceTick() < 0) {
                entity.clearFire();
                entity.setTicksFrozen(0);
            }
        }
        if (info.effects().contains(2) && entity.tickCount % 5 == 0 && TheNecklace.Events.TICK_MAP.containsKey(entity)) {
            if (TheNecklace.Events.TICK_MAP.get(entity) + 800 < entity.tickCount) {
                entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 610, 1));
            }
        }
    }

    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext context, ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> attributes = HashMultimap.create();
        CuriosApi.addSlotModifier(attributes, "charm", IItemHelper.getLocation(this), 1.0, AttributeModifier.Operation.ADD_VALUE);
        return attributes;
    }
}
