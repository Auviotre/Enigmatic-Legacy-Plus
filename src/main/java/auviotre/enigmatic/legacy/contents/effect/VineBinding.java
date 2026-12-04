package auviotre.enigmatic.legacy.contents.effect;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.registries.EnigmaticEffects;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import org.jetbrains.annotations.NotNull;

public class VineBinding extends MobEffect {
    public VineBinding() {
        super(MobEffectCategory.HARMFUL, 0xf678bf);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, EnigmaticLegacy.location("effect.vine_binding"), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, amplifier -> -0.6 - amplifier * 0.1);
    }

    public ParticleOptions createParticleOptions(MobEffectInstance effect) {
        return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.VINE.defaultBlockState());
    }

    @Mod(value = EnigmaticLegacy.MODID)
    @EventBusSubscriber(modid = EnigmaticLegacy.MODID)
    public static class Events {
        @SubscribeEvent
        public static void onLivingJump(LivingEvent.@NotNull LivingJumpEvent event) {
            LivingEntity entity = event.getEntity();
            if (entity.hasEffect(EnigmaticEffects.VINE_BINDING)) {
                entity.setDeltaMovement(0, 0, 0);
            }
        }
    }
}
