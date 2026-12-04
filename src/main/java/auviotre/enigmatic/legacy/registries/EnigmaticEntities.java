package auviotre.enigmatic.legacy.registries;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.contents.entity.IchorSprite;
import auviotre.enigmatic.legacy.contents.entity.PiglinWanderer;
import auviotre.enigmatic.legacy.contents.entity.misc.ExplorerMarker;
import auviotre.enigmatic.legacy.contents.entity.misc.PermanentItemEntity;
import auviotre.enigmatic.legacy.contents.entity.projectile.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

public class EnigmaticEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, EnigmaticLegacy.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<IchorSprite>> ICHOR_SPRITE = register("ichor_sprite", EntityType.Builder.of(IchorSprite::new, MobCategory.CREATURE).sized(0.35F, 0.6F).eyeHeight(0.36F).ridingOffset(0.04F).clientTrackingRange(8).updateInterval(2));
    public static final DeferredHolder<EntityType<?>, EntityType<PiglinWanderer>> PIGLIN_WANDERER = register("piglin_wanderer", EntityType.Builder.of(PiglinWanderer::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.79F).passengerAttachments(2.0125F).ridingOffset(-0.7F).clientTrackingRange(8));
    public static final DeferredHolder<EntityType<?>, EntityType<ExplorerMarker>> EXPLORER_MARKER = register("explorer_marker", EntityType.Builder.<ExplorerMarker>of(ExplorerMarker::new, MobCategory.MISC).sized(1.0F, 1.0F).eyeHeight(0.5F).clientTrackingRange(64).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<PermanentItemEntity>> PERMANENT_ITEM_ENTITY = register("permanent_item_entity", EntityType.Builder.<PermanentItemEntity>of(PermanentItemEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).eyeHeight(0.2F).clientTrackingRange(64).updateInterval(10));
    public static final DeferredHolder<EntityType<?>, EntityType<CobwebBall>> COBWEB_BALL = register("cobweb_ball", EntityType.Builder.<CobwebBall>of(CobwebBall::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(4).updateInterval(10));
    public static final DeferredHolder<EntityType<?>, EntityType<SoulFlameBall>> SOUL_FLAME_BALL = register("soul_flame_ball", EntityType.Builder.<SoulFlameBall>of(SoulFlameBall::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(12).updateInterval(1).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<OvergrowthArrow>> OVERGROWTH_ARROW = register("overgrowth_arrow", EntityType.Builder.<OvergrowthArrow>of(OvergrowthArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20));
    public static final DeferredHolder<EntityType<?>, EntityType<DragonBreathArrow>> DRAGON_BREATH_ARROW = register("dragon_breath_arrow", EntityType.Builder.<DragonBreathArrow>of(DragonBreathArrow::new, MobCategory.MISC).sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20));
    public static final DeferredHolder<EntityType<?>, EntityType<EngineHook>> ENGINE_HOOK = register("engine_hook", EntityType.Builder.<EngineHook>of(EngineHook::new, MobCategory.MISC).sized(0.2F, 0.2F).eyeHeight(0.1F).clientTrackingRange(64).updateInterval(20).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<AngelBeam>> ANGEL_BEAM = register("angel_beam", EntityType.Builder.<AngelBeam>of(AngelBeam::new, MobCategory.MISC).sized(0.16F, 0.16F).eyeHeight(0.08F).clientTrackingRange(64).updateInterval(20).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<StarlightMeteor>> STARLIGHT_METEOR = register("starlight_meteor", EntityType.Builder.of(StarlightMeteor::new, MobCategory.MISC).sized(0.4F, 0.4F).eyeHeight(0.1F).clientTrackingRange(64).updateInterval(20).fireImmune());
    public static final DeferredHolder<EntityType<?>, EntityType<ThrownIchorSpear>> THROWN_ICHOR_SPEAR = register("ichor_spear", EntityType.Builder.<ThrownIchorSpear>of(ThrownIchorSpear::new, MobCategory.MISC).sized(0.35F, 0.35F).clientTrackingRange(4).setUpdateInterval(20));
    public static final DeferredHolder<EntityType<?>, EntityType<UltimateWitherSkull>> ULTIMATE_WITHER_SKULL = register("ultimate_wither_skull", EntityType.Builder.<UltimateWitherSkull>of(UltimateWitherSkull::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(64));
    public static final DeferredHolder<EntityType<?>, EntityType<AbyssProjectile>> ABYSS_PROJECTILE = register("abyss_projectile", EntityType.Builder.<AbyssProjectile>of(AbyssProjectile::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(64).updateInterval(1).fireImmune());

    public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name, EntityType.Builder<T> builder) {
        return ENTITY_TYPES.register(name, () -> builder.build(EnigmaticLegacy.MODID + ":" + name));
    }

    @Mod(value = EnigmaticLegacy.MODID)
    @EventBusSubscriber(modid = EnigmaticLegacy.MODID)
    public static class Events {
        @SubscribeEvent
        private static void d(@NotNull EntityAttributeCreationEvent event) {
            event.put(ICHOR_SPRITE.get(), IchorSprite.createAttributes().build());
            event.put(PIGLIN_WANDERER.get(), PiglinWanderer.createAttributes().build());
        }
    }
}
