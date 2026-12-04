package auviotre.enigmatic.legacy.client.renderer;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.contents.entity.projectile.OvergrowthArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class OvergrowthArrowRender extends ArrowRenderer<OvergrowthArrow> {
    public static final ResourceLocation BLOOM = EnigmaticLegacy.location("textures/entity/projectiles/overgrowth_bloom_arrow.png");
    public static final ResourceLocation VINE = EnigmaticLegacy.location("textures/entity/projectiles/overgrowth_vine_arrow.png");

    public OvergrowthArrowRender(EntityRendererProvider.Context context) {
        super(context);
    }

    public ResourceLocation getTextureLocation(@NotNull OvergrowthArrow arrow) {
        return arrow.isVineMode() ? VINE : BLOOM;
    }
}
