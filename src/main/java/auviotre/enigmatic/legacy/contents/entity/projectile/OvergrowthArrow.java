package auviotre.enigmatic.legacy.contents.entity.projectile;

import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticEffects;
import auviotre.enigmatic.legacy.registries.EnigmaticEntities;
import auviotre.enigmatic.legacy.registries.EnigmaticParticles;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class OvergrowthArrow extends AbstractArrow {
    private static final EntityDataAccessor<Boolean> VINE = SynchedEntityData.defineId(OvergrowthArrow.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DRAG = SynchedEntityData.defineId(OvergrowthArrow.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> POWER = SynchedEntityData.defineId(OvergrowthArrow.class, EntityDataSerializers.INT);

    public OvergrowthArrow(EntityType<? extends AbstractArrow> type, Level world) {
        super(type, world);
    }

    public OvergrowthArrow(double x, double y, double z, Level level, @Nullable ItemStack bow) {
        super(EnigmaticEntities.OVERGROWTH_ARROW.get(), x, y, z, level, new ItemStack(Items.ARROW), bow);
        if (bow != null) {
            this.entityData.set(VINE, bow.getOrDefault(EnigmaticComponents.VINE_MODE, false));
            var holder = EnigmaticHandler.get(level, Registries.ENCHANTMENT, Enchantments.POWER);
            this.entityData.set(POWER, bow.getEnchantmentLevel(holder));
        }
    }

    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VINE, false);
        builder.define(POWER, 0);
        builder.define(DRAG, false);
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.inGround) {
                if (this.inGroundTime % 6 == 0) makeParticle(1);
            } else makeParticle(3);
        }


        if (this.isVineMode() && !this.hasDragged()) {
            if (this.getOwner() instanceof LivingEntity owner) {
                if (this.inGroundTime > 30) {
                    Vec3 delta = this.position().subtract(owner.position()).add(0, owner.getAttributeValue(Attributes.JUMP_STRENGTH) * 0.4F, 0);
                    Vec3 movement = owner.getDeltaMovement();
                    int time = this.inGroundTime - 30;
                    if (movement.length() < 2 && delta.length() > 1) {
                        if (time < 3) owner.addDeltaMovement(new Vec3(0, owner.getGravity() * 0.1 * (3 - time), 0));
                        owner.addDeltaMovement(delta.scale(1 / Mth.sqrt((float) delta.length())).scale(0.1 + time * 0.005));
                        owner.addDeltaMovement(new Vec3(0, owner.getGravity() * 0.24, 0));
                    }
                    if (owner.tickCount % 2 == 0) owner.heal(0.5F + (float) movement.length());
                    if (this.inGroundTime > 42) this.entityData.set(DRAG, true);

                } else if (this.level().isClientSide()) {
                    Vec3 delta = this.position().subtract(owner.position()).normalize().scale(0.5);
                    for (int i = 0; i < this.inGroundTime / 3; i++) {
                        double step = this.getRandom().nextFloat() + i;
                        double dx = owner.getRandomX(0.05F) + delta.x() * step;
                        double dy = owner.getY(0.3 + i * 0.02) + delta.y() * step;
                        double dz = owner.getRandomZ(0.05F) + delta.z() * step;
                        Vec3 vec = delta.scale(1 + this.getRandom().nextFloat());
                        this.level().addParticle(ColorParticleOption.create(EnigmaticParticles.SPELL.get(), 0xFF007B18), dx, dy, dz, vec.x, vec.y, vec.z);
                        if (this.getRandom().nextBoolean()) this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, dx, dy, dz, vec.x, vec.y, vec.z);
                    }
                }
            }
        }
    }

    private void makeParticle(int amount) {
        Vec3 movement = this.getDeltaMovement().normalize();
        for(int j = 0; j < amount; ++j) {
            double dx = this.getRandomX(0.2F) + movement.x() * (double) j / 1.25D;
            double dy = this.getRandomY() - 0.2F + movement.y() * (double) j / 1.25D;
            double dz = this.getRandomZ(0.2F) + movement.z() * (double) j / 1.25D;
            if (this.getRandom().nextBoolean())
                this.level().addParticle(ColorParticleOption.create(EnigmaticParticles.SPELL.get(), 0xFF007B18), dx, dy, dz, 0.0F, 0.0F, 0.0F);
            else this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, dx, dy, dz, 0.0F, 0.0F, 0.0F);
            if (!this.isVineMode()) this.level().addParticle(ParticleTypes.CHERRY_LEAVES, dx, dy, dz, 0.0F, 0.0F, 0.0F);
        }
    }

    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        Entity target = hitResult.getEntity();
        target.invulnerableTime = 0;
        if (!target.isAlive()) return;
        if (!(target instanceof LivingEntity living)) return;
        if (living.level().isClientSide()) return;

        if (this.isVineMode()) {
            living.addEffect(new MobEffectInstance(EnigmaticEffects.VINE_BINDING, 320, this.getBloomPower()));
        } else {
            MobEffectInstance instance = living.getEffect(EnigmaticEffects.BLOOMING);
            if (instance != null) {
                int duration = instance.getDuration() - 60 - this.getBloomPower() * 20;
                if (duration <= 0) living.removeEffect(EnigmaticEffects.BLOOMING);
                else instance.duration = duration;
            } else living.addEffect(new MobEffectInstance(EnigmaticEffects.BLOOMING, 400, this.getBloomPower()));
        }
    }

    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("Vine", this.isVineMode());
        compound.putInt("BloomPower", this.getBloomPower());
        compound.putBoolean("Drag", this.hasDragged());
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.entityData.set(VINE, compound.getBoolean("Vine"));
        this.entityData.set(POWER, compound.getInt("BloomPower"));
        this.entityData.set(DRAG, compound.getBoolean("Drag"));
    }

    public boolean isVineMode() {
        return this.entityData.get(VINE);
    }

    public boolean hasDragged() {
        return this.entityData.get(DRAG);
    }

    public int getBloomPower() {
        return this.entityData.get(POWER);
    }

    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }
}