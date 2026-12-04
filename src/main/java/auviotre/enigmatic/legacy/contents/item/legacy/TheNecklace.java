package auviotre.enigmatic.legacy.contents.item.legacy;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.api.item.IItemHelper;
import auviotre.enigmatic.legacy.contents.attachement.EnigmaticData;
import auviotre.enigmatic.legacy.contents.gui.NecklaceMenu;
import auviotre.enigmatic.legacy.contents.item.generic.BaseCurioItem;
import auviotre.enigmatic.legacy.contents.item.legacy.necklace.GenericNecklace;
import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticAttachments;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticSounds;
import auviotre.enigmatic.legacy.registries.EnigmaticTags;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.*;

import static auviotre.enigmatic.legacy.registries.EnigmaticItems.ICHOR_BOTTLE;
import static auviotre.enigmatic.legacy.registries.EnigmaticItems.INFERNAL_CINDER;

public class TheNecklace extends BaseCurioItem {
    private static final List<List<ItemLike>> UPGRADE_INGREDIENTS = List.of(
            List.of(Items.REDSTONE, Items.AMETHYST_SHARD, Items.DIAMOND, Items.GOLDEN_APPLE, Items.AIR),
            List.of(INFERNAL_CINDER, Items.GHAST_TEAR, Items.GLISTERING_MELON_SLICE, ICHOR_BOTTLE, Items.AIR)
    );

    public TheNecklace() {
        super(IItemHelper.singleProperties().fireResistant().component(EnigmaticComponents.INT, 0).component(EnigmaticComponents.BOOLEAN, false)
                .component(EnigmaticComponents.NECKLACE_INFO, Info.DEFAULT));
    }

    public static int getXpNeeded(ItemStack stack) {
        int level = Info.get(stack).level();
        int xp = Info.get(stack).exp;
        return 100 + level * 50 + level * level * 20 - xp;
    }

    public static ItemStack getNecklace(LivingEntity entity) {
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(entity);
        if (curios.isPresent()) {
            Optional<SlotResult> firstCurio = curios.get().findFirstCurio(stack -> stack.is(EnigmaticTags.Items.ENIGMATIC_NECKLACES));
            if (firstCurio.isPresent()) return firstCurio.get().stack();
        }
        return ItemStack.EMPTY;
    }

    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId(stack) + "_" + Info.get(stack).level();
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> list, TooltipFlag flag) {
        Info info = Info.get(stack);
        int level = info.level();
        List<Integer> effects = info.effects();
        int index = stack.getOrDefault(EnigmaticComponents.INT, 0);
        TooltipHandler.line(list);
        if (Screen.hasShiftDown()) {
            TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceEffects");
            if (effects.isEmpty()) TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceEffect0");
            else for (Integer effect : effects)
                TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceEffect" + effect, ChatFormatting.GOLD);
            if (level < 3) {
                TooltipHandler.line(list);
                if (!stack.getOrDefault(EnigmaticComponents.BOOLEAN, true)) {
                    int needed = getXpNeeded(stack);
                    if (needed > 0)
                        TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceXP", ChatFormatting.GOLD, needed);
                    if (level < 2) {
                        if (index < UPGRADE_INGREDIENTS.get(level).size() - 1) {
                            Item item = UPGRADE_INGREDIENTS.get(level).get(index).asItem();
                            TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceItem", ChatFormatting.GOLD, item.getDescription());
                        }
                    } else if (index == 0) {
                        TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceItem", ChatFormatting.GOLD, Component.translatable("tooltip.enigmaticlegacy.theNecklaceItemAlt"));
                    } else if (index == 1) {
                        Item heartItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse(info.heart()));
                        ItemLike material = GenericNecklace.materialOf(heartItem);
                        if (material != null) {
                            TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceItem", ChatFormatting.GOLD, material.asItem().getDescription());
                        }
                    }
                } else TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceMenu");
            }
        } else TooltipHandler.holdShift(list);
        TooltipHandler.line(list);
        TooltipHandler.line(list, "tooltip.enigmaticlegacy.theNecklaceLevel", ChatFormatting.GOLD, level);
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.getOrDefault(EnigmaticComponents.BOOLEAN, true))
            return InteractionResultHolder.pass(stack);
        player.startUsingItem(hand);
        if (!level.isClientSide) player.openMenu(new NecklaceMenu.Provider(stack.getHoverName()));
        return InteractionResultHolder.success(stack);
    }

    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.PRIMARY && slot.mayPickup(player) && slot.hasItem() && !other.isEmpty()) {
            Info info = Info.get(stack);
            if (!stack.getOrDefault(EnigmaticComponents.BOOLEAN, true) && getXpNeeded(stack) > 0 && other.is(Items.EXPERIENCE_BOTTLE)) {
                other.consume(1, player);
                stack.set(EnigmaticComponents.NECKLACE_INFO, Info.of(info.level(), info.exp() + 10, info.effects(), info.choices()));
                player.playSound(EnigmaticSounds.GENERIC.get(), 1.0F, 0.9F + 0.5F * player.getRandom().nextFloat());
                return true;
            }
            int index = stack.getOrDefault(EnigmaticComponents.INT, 0);
            boolean flag = false;
            if (info.level() < 2) {
                if (other.is(UPGRADE_INGREDIENTS.get(Info.get(stack).level()).get(index).asItem())) {
                    flag = true;
                }
            } else {
                if (index == 0 && GenericNecklace.isHeart(other.getItem())) {
                    stack.set(EnigmaticComponents.NECKLACE_INFO, Info.of(info.level(), info.exp(), info.effects(), List.of(), other.getItem().toString()));
                    flag = true;
                } else if (index == 1) {
                    Item heart = BuiltInRegistries.ITEM.get(ResourceLocation.parse(info.heart()));
                    ItemLike material = GenericNecklace.materialOf(heart);
                    if (material != null && other.is(material.asItem())) flag = true;
                }
            }
            if (flag) {
                other.consume(1, player);
                stack.set(EnigmaticComponents.INT, Math.clamp(index + 1, 0, 4));
                player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.9F + 0.5F * player.getRandom().nextFloat());
                return true;
            }
        }
        return super.overrideOtherStackedOnMe(stack, other, slot, action, player, access);
    }

    public void curioTick(SlotContext context, ItemStack stack) {
        LivingEntity entity = context.entity();
        Info info = Info.get(stack);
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
        if (info.effects().contains(2) && entity.tickCount % 5 == 0 && Events.TICK_MAP.containsKey(entity)) {
            if (Events.TICK_MAP.get(entity) + 800 < entity.tickCount) {
                entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 610, 1));
            }
        }
    }

    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        Info info = Info.get(stack);
        int index = stack.getOrDefault(EnigmaticComponents.INT, 0);
        int needed = getXpNeeded(stack);
        if (info.level() > 2 || needed > 0) return;
        if (info.level() < 2 && index >= UPGRADE_INGREDIENTS.get(info.level()).size() - 1) {
            List<Integer> choices = new ArrayList<>();
            int i = entity.getRandom().nextInt(4) + 1;
            if (info.level == 0) {
                for (int j = 1; j <= 4; j++) if (i != j) choices.add(j);
            } else {
                for (int c = 0; c < 100 && info.effects().contains(i); c++) i = entity.getRandom().nextInt(4) + 1;
                for (int j = 1; j <= 4; j++) if (i != j && !info.effects().contains(j)) choices.add(j);
                choices.add(5);
            }
            stack.set(EnigmaticComponents.NECKLACE_INFO, Info.of(info.level(), -needed, info.effects(), choices));
            stack.set(EnigmaticComponents.INT, 0);
            stack.set(EnigmaticComponents.BOOLEAN, true);
        } else if (info.level() == 2 && index > 1) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(info.heart()));
            GenericNecklace necklace = GenericNecklace.necklaceOf(item);
            if (necklace != null) {
                ItemStack instance = necklace.getDefaultInstance();
                instance.set(EnigmaticComponents.NECKLACE_INFO, Info.of(3, 0, info.effects(), List.of()));
                stack.shrink(1);
                if (entity instanceof Player player && player.addItem(instance)) return;
                Block.popResource(level, entity.blockPosition(), instance);
            }
        }
    }

    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return false;
    }

    public record Info(int level, int exp, List<Integer> effects, List<Integer> choices, String heart) {
        public static final Info DEFAULT = of(0, 0, List.of(), List.of());
        public static final Info RESULT = of(3, 0, List.of(), List.of());

        public static final MapCodec<Info> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.INT.fieldOf("level").forGetter(Info::level),
                Codec.INT.fieldOf("exp").forGetter(Info::exp),
                Codec.list(Codec.INT).fieldOf("effects").forGetter(Info::effects),
                Codec.list(Codec.INT).fieldOf("choices").forGetter(Info::choices),
                Codec.STRING.fieldOf("heart").forGetter(Info::heart)
        ).apply(instance, Info::of));

        public static final Codec<Info> CODEC = MAP_CODEC.codec();

        public static final StreamCodec<RegistryFriendlyByteBuf, Info> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, Info::level,
                ByteBufCodecs.INT, Info::exp,
                ByteBufCodecs.INT.apply(ByteBufCodecs.list()), Info::effects,
                ByteBufCodecs.INT.apply(ByteBufCodecs.list()), Info::choices,
                ByteBufCodecs.STRING_UTF8, Info::heart,
                Info::of);

        public static Info of(int level, int exp, List<Integer> effects, List<Integer> choices) {
            return new Info(level, exp, effects, choices, "minecraft:air");
        }

        public static Info of(int level, int exp, List<Integer> effects, List<Integer> choices, String heart) {
            return new Info(level, exp, effects, choices, heart);
        }

        public static Info get(ItemStack stack) {
            return stack.getOrDefault(EnigmaticComponents.NECKLACE_INFO, DEFAULT);
        }
    }

    @Mod(value = EnigmaticLegacy.MODID)
    @EventBusSubscriber(modid = EnigmaticLegacy.MODID)
    public static class Events {
        public static final Map<LivingEntity, Integer> TICK_MAP = new WeakHashMap<>();

        @SubscribeEvent
        private static void onEquip(@NotNull CurioCanEquipEvent event) {
            if (event.getStack().is(EnigmaticTags.Items.ENIGMATIC_NECKLACES)) {
                HolderLookup<Item> holder = event.getEntity().level().holderLookup(Registries.ITEM);
                holder.get(EnigmaticTags.Items.ENIGMATIC_NECKLACES).ifPresent(holders -> {
                    for (Holder<Item> itemHolder : holders) {
                        if (EnigmaticHandler.hasCurio(event.getEntity(), itemHolder.value())) {
                            event.setEquipResult(TriState.FALSE);
                            return;
                        }
                    }
                });
            }
        }

        @SubscribeEvent
        private static void onDamage(LivingDamageEvent.@NotNull Pre event) {
            LivingEntity entity = event.getEntity();
            ItemStack curio = getNecklace(entity);
            if (!curio.isEmpty()) {
                Info info = Info.get(curio);
                if (info.effects().contains(3) && entity.getHealth() * 2 > entity.getMaxHealth()) {
                    event.setNewDamage(event.getNewDamage() * 0.8F);
                }
                if (info.effects().contains(5) && event.getSource().getEntity() instanceof WitherBoss) {
                    event.setNewDamage(event.getNewDamage() * 0.8F);
                }
            }
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        private static void onTarget(@NotNull LivingChangeTargetEvent event) {
            LivingEntity target = event.getNewAboutToBeSetTarget();
            if (target == null) return;
            ItemStack curio = getNecklace(target);
            if (!curio.isEmpty()) {
                Info info = Info.get(curio);
                if (info.effects().contains(2)) {
                    TICK_MAP.put(target, target.tickCount);
                }
            }
        }

        @SubscribeEvent
        private static void onDamaged(LivingDamageEvent.@NotNull Post event) {
            LivingEntity entity = event.getEntity();
            ItemStack curio = getNecklace(entity);
            if (!curio.isEmpty()) {
                Info info = Info.get(curio);
                if (info.effects().contains(2)) {
                    TICK_MAP.put(entity, entity.tickCount);
                }
            }
            if (event.getSource().getEntity() instanceof LivingEntity attacker) {
                curio = getNecklace(entity);
                if (!curio.isEmpty()) {
                    Info info = Info.get(curio);
                    if (info.effects().contains(2)) {
                        TICK_MAP.put(attacker, attacker.tickCount);
                    }
                }
            }
        }

        @SubscribeEvent
        private static void onXPOrb(PlayerXpEvent.@NotNull XpChange event) {
            ItemStack curio = getNecklace(event.getEntity());
            if (!curio.isEmpty()) {
                int amount = event.getAmount();
                if (amount > 3) {
                    int absorb = amount / 3;
                    event.setAmount(amount - absorb);
                    Info info = Info.get(curio);
                    curio.set(EnigmaticComponents.NECKLACE_INFO, Info.of(info.level(), info.exp() + absorb, info.effects(), info.choices()));
                }
            }
        }
    }
}