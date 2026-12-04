package auviotre.enigmatic.legacy.contents.effect;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.registries.EnigmaticEffects;
import auviotre.enigmatic.legacy.registries.EnigmaticParticles;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class Blooming extends MobEffect {
    public Blooming() {
        super(MobEffectCategory.HARMFUL, 0xf678bf);
    }

    public ParticleOptions createParticleOptions(MobEffectInstance effect) {
        return ParticleTypes.CHERRY_LEAVES;
    }

    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        MobEffectInstance vine = entity.getEffect(EnigmaticEffects.VINE_BINDING);
        if (vine != null) {
            int damage = Mth.floor(1.0F + amplifier * 0.5F + vine.getAmplifier() * 0.25F);
            entity.hurt(entity.damageSources().magic(), damage);
            if (entity.level() instanceof ServerLevel level) {
                BlockParticleOption option = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.VINE.defaultBlockState());
                double width = entity.getBbWidth() / 2;
                double height = entity.getBbHeight() / 2;
                level.sendParticles(option, entity.getX(), entity.getY(0.5), entity.getZ(), 5, width, height, width, 0);
            }
        }
        return true;
    }

    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % (amplifier > 4 ? 15 : 20) == 0;
    }

    public static void makeBloom(LivingEntity target, MobEffectInstance instance) {
        if (!(target.level() instanceof ServerLevel level)) return;

        int amplifier = instance.getAmplifier();
        int amount = 12 + amplifier * 2;
        double radius = 1.0 + amplifier * 0.4;
        float damage = 9.0F + amplifier * 3.0F;

        level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY(0.5), target.getZ(), 1, 0, 0, 0, 0);
        level.sendParticles(ColorParticleOption.create(EnigmaticParticles.SPELL.get(), 0xFF007B18), target.getX(), target.getY(0.5), target.getZ(), amount, radius * 0.3, 0.5, radius * 0.3, 0.1);
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, target.getX(), target.getY(0.5), target.getZ(), amount, radius * 0.3, 0.5, radius * 0.3, 0.1);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY(0.5), target.getZ(), amount, radius * 0.3, 0.5, radius * 0.3, 0.1);
        level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 2.0F);

        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(radius), LivingEntity::isAlive);
        MobEffectInstance vine = target.getEffect(EnigmaticEffects.VINE_BINDING);
        if (vine != null) damage = damage * (1 + vine.getAmplifier() * 0.2F);
        for (LivingEntity entity : entities) {
            if (entity == target) {
                target.hurt(level.damageSources().magic(), damage);
                target.removeEffect(EnigmaticEffects.VINE_BINDING);
            } else {
                double dist = entity.position().distanceTo(target.position());
                float rangeDamage = (float) (1.0 - dist / radius) * damage;
                if (rangeDamage > 0) {
                    entity.hurt(level.damageSources().magic(), rangeDamage);
                    Vec3 knock = entity.position().subtract(target.position());
                    if (knock.lengthSqr() > 1.0E-4) {
                        knock = knock.normalize().scale(0.5);
                        entity.push(knock.x, 0.4, knock.z);
                    }
                }
            }

            if (entity instanceof Mob mob) {
                mob.setTarget(null);
                int duration = vine == null ? 240 : 240 + vine.getDuration() / 2;
                mob.addEffect(new MobEffectInstance(EnigmaticEffects.POISON, duration, amplifier / 2));
                mob.getPersistentData().putLong("BloomNoTarget", level.getGameTime() + 100);
            }
        }
    }

    @Mod(value = EnigmaticLegacy.MODID)
    @EventBusSubscriber(modid = EnigmaticLegacy.MODID)
    public static class Events {
        @SubscribeEvent
        public static void onChangeTarget(@NotNull LivingChangeTargetEvent event) {
            LivingEntity entity = event.getEntity();
            long until = entity.getPersistentData().getLong("BloomNoTarget");
            if (until > entity.level().getGameTime()) {
                event.setNewAboutToBeSetTarget(null);
            }
        }

        @SubscribeEvent(priority = EventPriority.LOW)
        public static void onEffectExpired(MobEffectEvent.@NotNull Expired event) {
            MobEffectInstance instance = event.getEffectInstance();
            if (instance != null && instance.is(EnigmaticEffects.BLOOMING)) {
                makeBloom(event.getEntity(), instance);
            }
        }

        @SubscribeEvent(priority = EventPriority.LOW)
        public static void onEffectExpired(MobEffectEvent.@NotNull Remove event) {
            MobEffectInstance instance = event.getEffectInstance();
            if (instance != null && instance.is(EnigmaticEffects.BLOOMING)) {
                makeBloom(event.getEntity(), instance);
            }
        }
    }
}
