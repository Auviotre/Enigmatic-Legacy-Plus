package auviotre.enigmatic.legacy.registries;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.contents.effect.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EnigmaticEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, EnigmaticLegacy.MODID);
    public static final DeferredHolder<MobEffect, MoltenHeart> MOLTEN_HEART = EFFECTS.register("molten_heart", MoltenHeart::new);
    public static final DeferredHolder<MobEffect, BlazingMight> BLAZING_MIGHT = EFFECTS.register("blazing_might", BlazingMight::new);
    public static final DeferredHolder<MobEffect, Poison> POISON = EFFECTS.register("poison", Poison::new);
    public static final DeferredHolder<MobEffect, Blooming> BLOOMING = EFFECTS.register("blooming", Blooming::new);
    public static final DeferredHolder<MobEffect, VineBinding> VINE_BINDING = EFFECTS.register("vine_binding", VineBinding::new);
    public static final DeferredHolder<MobEffect, IchorCurse> ICHOR_CURSE = EFFECTS.register("ichor_curse", IchorCurse::new);
    public static final DeferredHolder<MobEffect, IchorCorrosion> ICHOR_CORROSION = EFFECTS.register("ichor_corrosion", IchorCorrosion::new);
    public static final DeferredHolder<MobEffect, PureResistance> PURE_RESISTANCE = EFFECTS.register("pure_resistance", PureResistance::new);
    public static final DeferredHolder<MobEffect, StarlightBlessing> STARLIGHT_BLESSING = EFFECTS.register("starlight_blessing", StarlightBlessing::new);
    public static final DeferredHolder<MobEffect, BloodChalice> BLOOD_CHALICE = EFFECTS.register("blood_chalice", BloodChalice::new);
    public static final DeferredHolder<MobEffect, ViolenceCurse> VIOLENCE_CURSE = EFFECTS.register("violence_curse", ViolenceCurse::new);
    public static final DeferredHolder<MobEffect, AbyssCorruption> ABYSS_CORRUPTION = EFFECTS.register("abyss_corruption", AbyssCorruption::new);
}