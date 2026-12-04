package auviotre.enigmatic.legacy.mixin;

import auviotre.enigmatic.legacy.api.item.ISpellstone;
import auviotre.enigmatic.legacy.contents.entity.IchorSprite;
import auviotre.enigmatic.legacy.contents.item.charms.ScorchedCharm;
import auviotre.enigmatic.legacy.contents.item.rings.RedemptionRing;
import auviotre.enigmatic.legacy.contents.item.scrolls.CursedScroll;
import auviotre.enigmatic.legacy.contents.item.spellstones.ForgottenIce;
import auviotre.enigmatic.legacy.contents.item.combat.InfernalShield;
import auviotre.enigmatic.legacy.contents.item.combat.TotemOfMalice;
import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.packets.client.ForgerCrystalPacket;
import auviotre.enigmatic.legacy.packets.client.TotemOfMalicePacket;
import auviotre.enigmatic.legacy.registries.EnigmaticDamageTypes;
import auviotre.enigmatic.legacy.registries.EnigmaticEffects;
import auviotre.enigmatic.legacy.registries.EnigmaticEntities;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.common.extensions.ILivingEntityExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

import java.util.List;
import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity extends Entity implements ILivingEntityExtension {
    @Shadow
    protected ItemStack useItem;

    @Shadow
    private boolean effectsDirty;

    public MixinLivingEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Unique
    private static ItemStack getTotem(LivingEntity entity, DamageSource source) {
        ItemStack stack = ItemStack.EMPTY;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stackInHand = entity.getItemInHand(hand);
            if ((stackInHand.is(EnigmaticItems.TOTEM_OF_MALICE) || stackInHand.is(EnigmaticItems.TOTEM_OF_SPRITE)) && CommonHooks.onLivingUseTotem(entity, source, stackInHand, hand)) {
                stack = stackInHand;
                break;
            }
        }
        Optional<ICuriosItemHandler> curios = CuriosApi.getCuriosInventory(entity);
        if (curios.isPresent()) {
            Optional<SlotResult> firstCurio = curios.get().findFirstCurio(item -> (item.is(EnigmaticItems.TOTEM_OF_MALICE) || item.is(EnigmaticItems.TOTEM_OF_SPRITE)));
            if (firstCurio.isPresent()) stack = firstCurio.get().stack();
        }
        if (entity instanceof Player player && player.getCooldowns().isOnCooldown(stack.getItem()))
            return ItemStack.EMPTY;
        return stack;
    }

    @Shadow
    public abstract boolean isUsingItem();

    @Shadow
    public abstract ItemStack getItemInHand(InteractionHand hand);

    @Shadow
    public abstract void setHealth(float health);

    @Shadow
    public abstract boolean removeEffectsCuredBy(EffectCure cure);

    @Shadow
    public abstract float getMaxHealth();

    @Inject(method = "tick", at = @At("TAIL"))
    public void tickMix(CallbackInfo info) {
        if (this.level().isClientSide && ForgottenIce.freezingBoost.get() && this.isFullyFrozen() && Math.random() > 0.25D) {
            this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.6D), this.getRandomY() + 0.1D, this.getRandomZ(0.6D), 0.0D, -0.05D, 0.0D);
        }
        if (!this.canFreeze() && this.getTicksFrozen() > 0) this.setTicksFrozen(0);
    }

    @Inject(method = "tickEffects", at = @At("RETURN"))
    public void tickEffectsMix(CallbackInfo ci) {
        if (this.self().getRandom().nextBoolean() && this.self().hasEffect(EnigmaticEffects.STARLIGHT_BLESSING))
            this.effectsDirty = true;
    }

    @Inject(method = "canFreeze", at = @At("RETURN"), cancellable = true)
    public void canFreezeMix(CallbackInfoReturnable<Boolean> info) {
        info.setReturnValue(info.getReturnValue() && !ISpellstone.get(this.self()).is(EnigmaticItems.FORGOTTEN_ICE));
        // && EnchantmentHelper.getEnchantmentLevel(EnigmaticAddonEnchantments.FROST_PROTECTION, this.self()) < 16
        // !this.self().hasEffect(EnigmaticAddonEffects.FROZEN_HEART_EFFECT) &&
    }

    @Inject(method = "isDamageSourceBlocked", at = @At("HEAD"), cancellable = true)
    private void onDamageSourceBlocking(DamageSource source, CallbackInfoReturnable<Boolean> info) {
        if (EnigmaticHandler.onDamageSourceBlocking(this.self(), this.useItem, source)) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "isBlocking", at = @At("HEAD"), cancellable = true)
    private void isBlockingMix(CallbackInfoReturnable<Boolean> info) {
        if (this.isUsingItem() && this.useItem.getItem() instanceof InfernalShield) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "canStandOnFluid", at = @At("RETURN"), cancellable = true)
    public void canStandOnFluidMix(FluidState fluidState, @NotNull CallbackInfoReturnable<Boolean> info) {
        if (!info.getReturnValue() && fluidState.is(FluidTags.LAVA)) {
            if (this.self().isCrouching()) return;
            info.setReturnValue(ScorchedCharm.EQUIP_LIST.contains(this.self()));
        }
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"), cancellable = true)
    private void checkMalice(@NotNull DamageSource source, CallbackInfoReturnable<Boolean> info) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || info.getReturnValue()) return;
        if (EnigmaticHandler.isTheOne(this.self())) {
            ItemStack totem = getTotem(this.self(), source);
            if (totem.is(EnigmaticItems.TOTEM_OF_MALICE) && TotemOfMalice.getDurability(totem) > 0) {
                TotemOfMalice.hurtAndBreak(totem, this.self());
                totem = totem.copy();
                if (this.self() instanceof ServerPlayer player) {
                    player.awardStat(Stats.ITEM_USED.get(EnigmaticItems.TOTEM_OF_MALICE.get()), 1);
                    CriteriaTriggers.USED_TOTEM.trigger(player, totem);
                    player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
                }

                float damage = this.getMaxHealth() * (0.8F + CursedScroll.getItemCurseLevel(totem) * 0.3F);
                List<LivingEntity> entities = level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8));

                for (LivingEntity entity : entities) {
                    if (entity == this.self()) continue;
                    entity.knockback(0.45F, entity.getX() - this.getX(), entity.getZ() - this.getZ());
                    entity.hurt(EnigmaticDamageTypes.source(level(), EnigmaticDamageTypes.EVIL_CURSE, this), damage);
                    entity.invulnerableTime = 0;
                    if (entity.level() instanceof ServerLevel level) {
                        double hOffset = entity.getBbWidth() / 6;
                        double yOffset = entity.getBbHeight() / 4;
                        level.sendParticles(ParticleTypes.WITCH, entity.getX(), entity.getY(0.5), entity.getZ(), 12, hOffset, yOffset, hOffset, 0.01);
                    }
                }

                this.setHealth(Math.max(1.0F, this.getMaxHealth() - 1.0F));
                this.removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM);
                if (this.isOnFire()) this.clearFire();
                if (this.isFreezing()) this.setTicksFrozen(0);
                if (level() instanceof ServerLevel level)
                    PacketDistributor.sendToPlayersNear(level, null, this.getX(), this.getY(), this.getZ(), 32, new TotemOfMalicePacket(this.position(), totem));

                info.setReturnValue(true);
                return;
            } else if (totem.is(EnigmaticItems.TOTEM_OF_SPRITE)) {
                if (this.self() instanceof ServerPlayer player) {
                    player.awardStat(Stats.ITEM_USED.get(EnigmaticItems.TOTEM_OF_SPRITE.get()), 1);
                    CriteriaTriggers.USED_TOTEM.trigger(player, totem);
                    player.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
                }
                this.setHealth(this.getMaxHealth() * 0.75F);
                this.removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM);
                this.self().addEffect(new MobEffectInstance(EnigmaticEffects.PURE_RESISTANCE, 200, 3));
                if (source.getEntity() instanceof LivingEntity attacker)
                    attacker.knockback(0.2F, Mth.sin((float) Math.toRadians(this.getYRot())), -Mth.cos((float) Math.toRadians(this.getYRot())));
                if (this.isOnFire()) this.clearFire();
                if (this.isFreezing()) this.setTicksFrozen(0);
                if (level() instanceof ServerLevel level) {
                    PacketDistributor.sendToPlayersNear(level, null, this.getX(), this.getY(), this.getZ(), 32, new ForgerCrystalPacket(this.position(), totem.copy()));
                    IchorSprite sprite = EnigmaticEntities.ICHOR_SPRITE.get().create(level);
                    if (sprite != null) {
                        sprite.setPos(this.getEyePosition());
                        sprite.setOwner(this.self());
                        sprite.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200));
                        level.addFreshEntity(sprite);
                        level.sendParticles(ParticleTypes.EXPLOSION, sprite.getX(), sprite.getY(), sprite.getZ(), 1, 0, 0, 0, 0);
                    }
                }
                totem.consume(1, this.self());
                info.setReturnValue(true);
            }
        }
        ItemStack curio = EnigmaticHandler.getCurio(this.self(), EnigmaticItems.FORGER_CRYSTAL);
        if (!curio.isEmpty() && RedemptionRing.Helper.canUseRelic(this.self())) {
            Iterable<ItemStack> slots = this.self().getAllSlots();
            ItemStack unbreakable = null;
            for (ItemStack slot : slots) {
                if (slot.has(DataComponents.UNBREAKABLE)) {
                    unbreakable = slot;
                    break;
                }
            }
            if (unbreakable != null) {
                unbreakable.remove(DataComponents.UNBREAKABLE);

                this.setHealth(Math.max(2.0F, this.getMaxHealth() * 0.1F));
                this.removeEffectsCuredBy(EffectCures.PROTECTED_BY_TOTEM);
                this.self().addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
                this.self().addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
                this.self().addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
                if (level() instanceof ServerLevel level)
                    PacketDistributor.sendToPlayersNear(level, null, this.getX(), this.getY(), this.getZ(), 32, new ForgerCrystalPacket(this.position(), curio.copy()));

                info.setReturnValue(true);
            }
        }
    }
}
