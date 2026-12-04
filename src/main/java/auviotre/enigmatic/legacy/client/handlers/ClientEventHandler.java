package auviotre.enigmatic.legacy.client.handlers;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.api.item.ISpellstone;
import auviotre.enigmatic.legacy.client.KeyHandler;
import auviotre.enigmatic.legacy.contents.attachement.EnigmaticData;
import auviotre.enigmatic.legacy.contents.item.etherium.EtheriumArmor;
import auviotre.enigmatic.legacy.contents.item.etherium.EtheriumProperties;
import auviotre.enigmatic.legacy.contents.item.food.ForbiddenFruit;
import auviotre.enigmatic.legacy.contents.item.generic.BaseElytraItem;
import auviotre.enigmatic.legacy.contents.item.rings.RedemptionRing;
import auviotre.enigmatic.legacy.contents.item.spellstones.OceanStone;
import auviotre.enigmatic.legacy.contents.item.spellstones.other.Spelltuner;
import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.handlers.TooltipHandler;
import auviotre.enigmatic.legacy.packets.server.EnderRingKeyPacket;
import auviotre.enigmatic.legacy.packets.server.ScrollKeyPacket;
import auviotre.enigmatic.legacy.packets.server.SpellstoneKeyPacket;
import auviotre.enigmatic.legacy.registries.EnigmaticAttachments;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticEffects;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import com.illusivesoulworks.caelus.api.RenderCapeEvent;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

@Mod(value = EnigmaticLegacy.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = EnigmaticLegacy.MODID, value = Dist.CLIENT)
public class ClientEventHandler {
    public static final ResourceLocation ETHEREAL_SHIELD_SPRITE = EnigmaticLegacy.location("hud/ethereal_shield");
    public static final ResourceLocation ETHEREAL_SHIELD_HIGHLIGHT_SPRITE = EnigmaticLegacy.location("hud/ethereal_shield_highlight");
    public static final ResourceLocation FORBIDDEN_FOOD_FULL_SPRITE = EnigmaticLegacy.location("hud/forbidden_food_full");
    public static final ResourceLocation FORBIDDEN_FOOD_HALF_SPRITE = EnigmaticLegacy.location("hud/forbidden_food_half");
    public static final ResourceLocation FORBIDDEN_FOOD_EMPTY_SPRITE = EnigmaticLegacy.location("hud/forbidden_food_empty");
    public static final ResourceLocation LAVA_BAR_PROGRESS_SPRITE = EnigmaticLegacy.location("hud/lava_bar_progress");
    public static final ResourceLocation LAVA_BAR_BACKGROUND_SPRITE = EnigmaticLegacy.location("hud/lava_bar_background");
    public static int darkenTick = 0;
    public static int darkenLastTick = 0;
    public static float violenceTimer = 0;
    public static float violenceLastTimer = 0;
    private static boolean spaceDown = false;

    @SubscribeEvent
    private static void onTooltipRendering(RenderTooltipEvent.@NotNull Color event) {
        ItemStack stack = event.getItemStack();
        if (!stack.isEmpty()) {
            if (EnigmaticHandler.isCursedItem(stack)) {
                if (EnigmaticHandler.isTheBlessedOne(Minecraft.getInstance().player) && EnigmaticHandler.isBlessedItem(stack)) {
                    event.setBackground(0xF01a0a07);
                    event.setBorderStart(0xF0FFA400);
                    event.setBorderEnd(0x80D07540);
                } else if (EnigmaticHandler.isEldritchItem(stack)) {
                    event.setBackground(0xF0201020);
                    event.setBorderStart(0xF08F609A);
                    event.setBorderEnd(0x805A3A7A);
                } else {
                    event.setBackground(0xF0201010);
                    event.setBorderStart(0xF0A01000);
                    event.setBorderEnd(0x70901000);
                }
            } else if (EnigmaticHandler.isBlessedItem(stack)) {
                event.setBackground(0xF01a0a07);
                event.setBorderStart(0xF0FFA400);
                event.setBorderEnd(0x80D07540);
            }
            if (stack.is(EnigmaticItems.CURSED_RING)) {
                event.setBackground(0xF0201010);
                event.setBorderStart(0xF0A01000);
                event.setBorderEnd(0x70901000);
            } else if (stack.is(EnigmaticItems.REDEMPTION_RING)) {
                event.setBackground(0xF01a0a07);
                event.setBorderStart(0xF0FFA400);
                event.setBorderEnd(0x80D07540);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onTooltip(@NotNull ItemTooltipEvent event) {
        Player player = event.getEntity();
        if (player == null) return;
        if (!player.hasInfiniteMaterials()) {
            if (EnigmaticHandler.isCursedItem(event.getItemStack())) {
                if (EnigmaticHandler.isBlessedItem(event.getItemStack()) && RedemptionRing.Helper.canUseRelic(player))
                    return;
                if (!EnigmaticHandler.isTheCursedOne(player)) {
                    event.getToolTip().replaceAll(component -> {
                        if (component.getContents() instanceof TranslatableContents locations) {
                            if (locations.getKey().equals("tooltip.enigmaticlegacy.cursedOnesOnly"))
                                return component;
                            if (locations.getKey().equals("tooltip.enigmaticlegacy.worthyOnesOnly"))
                                return component;
                        }

                        return Component.literal(TooltipHandler.obscureString(component.getString(), player.getRandom())).withStyle(component.getStyle());
                    });
                }
            }
        }

        if (EnigmaticHandler.isTheBlessedOne(player)) {
            event.getToolTip().replaceAll(component -> {
                if (component.getContents() instanceof TranslatableContents locations) {
                    if (locations.getKey().equals("enchantment.enigmaticlegacyplus.redemption_curse"))
                        return Component.translatable("enchantment.enigmaticlegacyplus.redemption_blessing").withStyle(ChatFormatting.GOLD);
                }
                return component;
            });
        }
    }

    @SubscribeEvent
    private static void onClientTick(ClientTickEvent.Pre event) {
        LocalPlayer player = Minecraft.getInstance().player;
        darkenLastTick = darkenTick;
        violenceLastTimer = violenceTimer;
        if (EnigmaticHandler.hasCurio(player, EnigmaticItems.VIOLENCE_SCROLL)) {
            ItemStack curio = EnigmaticHandler.getCurio(player, EnigmaticItems.VIOLENCE_SCROLL);
            violenceTimer = curio.getOrDefault(EnigmaticComponents.VIOLENCE_CURSE_TIMER, 0);
        } else violenceTimer = 0;
        if (player != null && player.getUseItem().is(EnigmaticItems.ANNIHILATING_SWORD) && player.getUsedItemHand().equals(InteractionHand.MAIN_HAND)) {
            int tick = 24 - player.getUseItemRemainingTicks();
            darkenTick = Math.max((int) violenceTimer, tick * tick);
        } else darkenTick = (int) violenceTimer;

        if (Minecraft.getInstance().getConnection() == null) return;

        if (!ISpellstone.get(player).isEmpty() && KeyHandler.SPELLSTONE.get().consumeClick())
            PacketDistributor.sendToServer(new SpellstoneKeyPacket());
        if (KeyHandler.SCROLL.get().consumeClick())
            PacketDistributor.sendToServer(new ScrollKeyPacket());
        if (KeyHandler.ENDER_RING.get().consumeClick())
            PacketDistributor.sendToServer(new EnderRingKeyPacket(ItemStack.EMPTY));

        boolean down = Minecraft.getInstance().options.keyJump.isDown();
        boolean jumpClicked = false;
        if (spaceDown != down) {
            spaceDown = down;
            if (spaceDown) jumpClicked = true;
        }

        if (jumpClicked) {
            if (ISpellstone.get(player).is(EnigmaticItems.ANGEL_BLESSING) && player != null) {
                if (!player.isInWater() && !player.onGround() && !player.isSpectator()) {
                    PacketDistributor.sendToServer(new SpellstoneKeyPacket());
                }
            }
        }
    }

    @SubscribeEvent
    private static void onFogRender(ViewportEvent.RenderFog event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        if (event.getType() == FogType.LAVA) {
            if (player.hasEffect(EnigmaticEffects.MOLTEN_HEART)) {
                event.setNearPlaneDistance(0.0F);
                event.setFarPlaneDistance(6.0F);
                event.setCanceled(true);
            } else if (EnigmaticHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE)) {
                event.setNearPlaneDistance(0.0F);
                event.setFarPlaneDistance(10.0F);
                event.setCanceled(true);
            }
        }
        ItemStack curio = EnigmaticHandler.getCurio(player, EnigmaticItems.VIOLENCE_SCROLL);
        if (!curio.isEmpty() && event.getCamera().getFluidInCamera() == FogType.NONE) {
            float timer = 1.0F - (float) Math.clamp(Mth.lerp(event.getPartialTick(), violenceLastTimer, violenceTimer) / 800.0F, 0.0F, 1.0F);
            float f = Math.max(event.getFarPlaneDistance() * (float) Math.pow(timer, 6.0F), 24.0F);
            event.setNearPlaneDistance(event.getMode() == FogRenderer.FogMode.FOG_SKY ? 0.0F : f * 0.6F);
            event.setFarPlaneDistance(f);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    private static void getFogColor(ViewportEvent.ComputeFogColor event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        ItemStack curio = EnigmaticHandler.getCurio(player, EnigmaticItems.VIOLENCE_SCROLL);
        if (!curio.isEmpty()) {
            float timer = 1.0F - (float) Math.clamp(Mth.lerp(event.getPartialTick(), violenceLastTimer, violenceTimer) / 800.0F, 0.0F, 1.0F);
            event.setBlue(event.getBlue() * timer + (1 - timer) * 0.07F);
            event.setGreen(event.getGreen() * timer + (1 - timer) * 0.06F);
            event.setRed(event.getRed() * timer + (1 - timer) * 0.12F);
        }
    }

    @SubscribeEvent
    private static void renderNameplate(RenderNameTagEvent event) {
        if (event.getEntity() == Minecraft.getInstance().player) {
            ItemStack insignia = EnigmaticHandler.getCurio(Minecraft.getInstance().player, EnigmaticItems.INSIGNIA);
            if (!insignia.isEmpty() && insignia.getOrDefault(EnigmaticComponents.BOOLEAN, false))
                event.setCanRender(TriState.TRUE);
        }
    }

    @SubscribeEvent
    private static void renderCape(@NotNull RenderCapeEvent event) {
        if (!BaseElytraItem.getElytra(event.getEntity()).isEmpty()) event.setCanceled(true);
    }

    @SubscribeEvent
    private static void renderScreenEffect(@NotNull RenderBlockScreenEffectEvent event) {
        RenderBlockScreenEffectEvent.OverlayType overlayType = event.getOverlayType();
        Player player = event.getPlayer();
        if (overlayType.equals(RenderBlockScreenEffectEvent.OverlayType.FIRE)) {
            if (EnigmaticHandler.hasCurio(player, EnigmaticItems.BLAZING_CORE)) {
                event.setCanceled(true);
            } else if (EnigmaticHandler.hasCurio(player, EnigmaticItems.SCORCHED_CHARM)) {
                event.setCanceled(true);
            } else if (EnigmaticHandler.hasCurio(player, EnigmaticItems.THE_CUBE)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(receiveCanceled = true)
    private static void onOverlayRender(RenderGuiLayerEvent.@NotNull Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ItemStack spellstone = ISpellstone.get(player);
        GuiGraphics guiGraphics = event.getGuiGraphics();
        if (minecraft.options.hideGui) return;
        if (event.getName().equals(VanillaGuiLayers.AIR_LEVEL) && OceanStone.preventOxygenBarRender.get()) {
            if (Spelltuner.hasTune(player, EnigmaticItems.OCEAN_STONE) || spellstone.is(EnigmaticItems.OCEAN_STONE) || spellstone.is(EnigmaticItems.VOID_PEARL)) {
                event.setCanceled(true);
            }
        } else if (event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) && player != null && (EtheriumProperties.hasShield(player) || player.getData(EnigmaticAttachments.ENIGMATIC_DATA).getEtherealShield() > 0)) {
            if (minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer() && EtheriumArmor.etheriumShieldIcon.get()) {
                EnigmaticData data = player.getData(EnigmaticAttachments.ENIGMATIC_DATA);
                long timer = data.getEtheriumShieldTick();
                int x = guiGraphics.guiWidth() / 2 - 101 + EtheriumArmor.iconOffsetX.get();
                int y = guiGraphics.guiHeight() - minecraft.gui.rightHeight + EtheriumArmor.iconOffsetY.get();
                if (timer > 5) y += timer / 2 % 2 == 0 ? 1 : -1;
                RenderSystem.enableBlend();
                guiGraphics.blitSprite(ETHEREAL_SHIELD_SPRITE, x, y, 9, 9);
                if (timer > 0) guiGraphics.blitSprite(ETHEREAL_SHIELD_HIGHLIGHT_SPRITE, x, y, 9, 9);
                RenderSystem.disableBlend();
            }
        } else if (event.getName().equals(VanillaGuiLayers.EXPERIENCE_LEVEL) && player != null && spellstone.is(EnigmaticItems.BLAZING_CORE)) {
            if (minecraft.gameMode != null && minecraft.gameMode.hasExperience()) {
                EnigmaticData data = player.getData(EnigmaticAttachments.ENIGMATIC_DATA);
                int timer = data.getFireImmunityTimer();
                int lastTimer = data.getFireImmunityTimerLast();
                if (timer == 0 && lastTimer == 0) return;
                event.setCanceled(true);
                String title = I18n.get("gui.enigmaticlegacy.blazing_core_bar_title");
                Font font = minecraft.font;
                int x = (guiGraphics.guiWidth() - font.width(title)) / 2 + 1;
                int y = guiGraphics.guiHeight() - 31 - 4;
                int boundaryColor = 5832704;
                guiGraphics.drawString(font, title, x + 1, y, boundaryColor);
                guiGraphics.drawString(font, title, x - 1, y, boundaryColor);
                guiGraphics.drawString(font, title, x, y + 1, boundaryColor);
                guiGraphics.drawString(font, title, x, y - 1, boundaryColor);
                guiGraphics.drawString(font, title, x, y, 16770638);
            }
        } else if (event.getName().equals(VanillaGuiLayers.EXPERIENCE_BAR) && player != null && spellstone.is(EnigmaticItems.BLAZING_CORE)) {
            if (minecraft.gameMode != null && minecraft.gameMode.hasExperience()) {
                EnigmaticData data = player.getData(EnigmaticAttachments.ENIGMATIC_DATA);
                int timer = data.getFireImmunityTimer();
                int lastTimer = data.getFireImmunityTimerLast();
                if (timer == 0 && lastTimer == 0) return;
                event.setCanceled(true);
                int cap = data.getFireImmunityCap();
                DeltaTracker partialTick = event.getPartialTick();
                float barFiller = Mth.lerp(partialTick.getGameTimeDeltaTicks(), lastTimer, timer) / cap;
                barFiller = (float) Math.pow(barFiller, 2);
                int k = (int) (barFiller * 183.0F);
                int x = guiGraphics.guiWidth() / 2 - 91;
                int y = guiGraphics.guiHeight() - 32 + 3;
                RenderSystem.enableBlend();
                guiGraphics.blitSprite(LAVA_BAR_BACKGROUND_SPRITE, 182, 5, 0, 0, x, y, 182, 5);
                guiGraphics.blitSprite(LAVA_BAR_PROGRESS_SPRITE, 182, 5, 0, 0, x, y, k, 5);
                RenderSystem.disableBlend();
            }
        } else if (event.getName().equals(VanillaGuiLayers.FOOD_LEVEL) && minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer()) {
            if (ForbiddenFruit.isForbiddenCursed(player)) {
                event.setCanceled(true);

                RenderSystem.enableBlend();
                int left = guiGraphics.guiWidth() / 2 + 91;
                int top = guiGraphics.guiHeight() - minecraft.gui.rightHeight;
                minecraft.gui.rightHeight += 10;
                FoodData stats = player.getFoodData();
                int level = stats.getFoodLevel();

                int barPx = 8;
                int barNum = 10;

                for (int i = 0; i < barNum; ++i) {
                    int idx = i * 2 + 1;
                    int x = left - i * barPx - 9;
                    int y = top;
                    if (minecraft.gui.getGuiTicks() % (level * 3 + 1) == 0) {
                        y = top + (player.getRandom().nextInt(3) - 1);
                    }
                    guiGraphics.blitSprite(FORBIDDEN_FOOD_EMPTY_SPRITE, x, y, 9, 9);
                    if (idx < level) {
                        guiGraphics.blitSprite(FORBIDDEN_FOOD_FULL_SPRITE, x, y, 9, 9);
                    } else if (idx == level) {
                        guiGraphics.blitSprite(FORBIDDEN_FOOD_HALF_SPRITE, x, y, 9, 9);
                    }
                }
                RenderSystem.disableBlend();
            }
        }
    }
}