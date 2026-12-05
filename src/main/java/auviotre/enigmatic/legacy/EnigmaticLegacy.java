package auviotre.enigmatic.legacy;

import auviotre.enigmatic.legacy.client.ClientConfig;
import auviotre.enigmatic.legacy.client.handlers.QuoteHandler;
import auviotre.enigmatic.legacy.compat.CompatHandler;
import auviotre.enigmatic.legacy.contents.item.charms.ScorchedCharm;
import auviotre.enigmatic.legacy.contents.item.legacy.TheNecklace;
import auviotre.enigmatic.legacy.contents.item.misc.SoulCrystal;
import auviotre.enigmatic.legacy.contents.item.rings.CursedRing;
import auviotre.enigmatic.legacy.contents.item.rings.DesolationRing;
import auviotre.enigmatic.legacy.contents.item.scrolls.NightScroll;
import auviotre.enigmatic.legacy.contents.item.spellstones.TheCube;
import auviotre.enigmatic.legacy.contents.item.tools.ChaosElytra;
import auviotre.enigmatic.legacy.contents.item.tools.SoulCompass;
import auviotre.enigmatic.legacy.handlers.SoulArchive;
import auviotre.enigmatic.legacy.packets.ClientPayloadHandler;
import auviotre.enigmatic.legacy.packets.client.*;
import auviotre.enigmatic.legacy.packets.server.*;
import auviotre.enigmatic.legacy.proxy.ClientProxy;
import auviotre.enigmatic.legacy.proxy.CommonProxy;
import auviotre.enigmatic.legacy.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.locating.IModFile;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Optional;

@Mod(EnigmaticLegacy.MODID)
public class EnigmaticLegacy {
    public static final String MODID = "enigmaticlegacyplus";
    public static final Logger LOGGER = LoggerFactory.getLogger("EnigmaticLegacy");
    public static final CommonProxy PROXY = FMLEnvironment.dist.isClient() ? new ClientProxy() : new CommonProxy();

    public EnigmaticLegacy(IEventBus eventBus, @NotNull ModContainer container) {
        EnigmaticItems.ITEMS.register(eventBus);
        EnigmaticMenus.MENUS.register(eventBus);
        EnigmaticBlocks.BLOCKS.register(eventBus);
        EnigmaticSounds.SOUNDS.register(eventBus);
        EnigmaticEffects.EFFECTS.register(eventBus);
        EnigmaticPotions.POTIONS.register(eventBus);
        EnigmaticRecipes.RECIPE_TYPES.register(eventBus);
        EnigmaticMemories.MEMORY_TYPE.register(eventBus);
        EnigmaticAttributes.ATTRIBUTES.register(eventBus);
        EnigmaticEntities.ENTITY_TYPES.register(eventBus);
        EnigmaticComponents.COMPONENTS.register(eventBus);
        EnigmaticTriggers.TRIGGER_TYPES.register(eventBus);
        EnigmaticTabs.CREATIVE_MODE_TABS.register(eventBus);
        EnigmaticRecipes.RECIPE_SERIALIZERS.register(eventBus);
        EnigmaticParticles.PARTICLE_TYPES.register(eventBus);
        EnigmaticAttachments.ATTACHMENT_TYPES.register(eventBus);
        EnigmaticBlockEntities.BLOCK_ENTITIES.register(eventBus);
        EnigmaticLoots.LOOT_CONDITIONS.register(eventBus);
        EnigmaticLoots.LOOT_MODIFIERS.register(eventBus);
        EnigmaticStructureTypes.STRUCTURE_TYPES.register(eventBus);
        EnigmaticStructureTypes.STRUCTURE_PIECE_TYPES.register(eventBus);

        NeoForge.EVENT_BUS.register(this);
        eventBus.addListener(this::onCommonSetup);
        eventBus.addListener(this::onPacketSetup);
        eventBus.addListener(this::attributeSetup);
        eventBus.addListener(this::addCreative);

        container.registerConfig(ModConfig.Type.SERVER, ELConfig.SPEC);
        if (FMLEnvironment.dist.isClient()) {
            eventBus.addListener(this::onClientSetup);
            eventBus.addListener(this::addPackFinders);
            NeoForge.EVENT_BUS.register(QuoteHandler.INSTANCE);
            container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
            container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }

        CompatHandler.getInstance().register(eventBus);
    }

    public static ResourceLocation location(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    private void onClientSetup(final FMLClientSetupEvent event) {
        PROXY.clientInit();
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        PROXY.init();
    }

    public void onPacketSetup(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MODID + ".1.0").optional();
        registrar.playToServer(EnderRingKeyPacket.TYPE, EnderRingKeyPacket.STREAM_CODEC, EnderRingKeyPacket::handle);
        registrar.playToServer(EmptyLeftClickPacket.TYPE, EmptyLeftClickPacket.STREAM_CODEC, EmptyLeftClickPacket::handle);
        registrar.playToServer(ToggleMagnetEffectKeyPacket.TYPE, ToggleMagnetEffectKeyPacket.STREAM_CODEC, ToggleMagnetEffectKeyPacket::handle);
        registrar.playToServer(SpellstoneKeyPacket.TYPE, SpellstoneKeyPacket.STREAM_CODEC, SpellstoneKeyPacket::handle);
        registrar.playToServer(ScrollKeyPacket.TYPE, ScrollKeyPacket.STREAM_CODEC, ScrollKeyPacket::handle);
        registrar.playToServer(LoreInscriberRenamePacket.TYPE, LoreInscriberRenamePacket.STREAM_CODEC, LoreInscriberRenamePacket::handle);
        registrar.playToServer(UpdateElytraBoostPacket.TYPE, UpdateElytraBoostPacket.STREAM_CODEC, UpdateElytraBoostPacket::handle);
        registrar.playToClient(EnderRingGrabItemPacket.TYPE, EnderRingGrabItemPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(EnigmaticDataSyncPacket.TYPE, EnigmaticDataSyncPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(ForceProjectileRotationsPacket.TYPE, ForceProjectileRotationsPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(PlayerMotionPacket.TYPE, PlayerMotionPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(PermanentDeathPacket.TYPE, PermanentDeathPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(IchorSpriteBeamPacket.TYPE, IchorSpriteBeamPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(TotemOfMalicePacket.TYPE, TotemOfMalicePacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(ForgerCrystalPacket.TYPE, ForgerCrystalPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(SacredChalicePacket.TYPE, SacredChalicePacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(SoulCompassUpdatePacket.TYPE, SoulCompassUpdatePacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(ChaosDescendingPacket.TYPE, ChaosDescendingPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(TheCubeRevivePacket.TYPE, TheCubeRevivePacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(SlotUnlockToastPacket.TYPE, SlotUnlockToastPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(PlayQuotePacket.TYPE, PlayQuotePacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(SpellstoneSwordPacket.TYPE, SpellstoneSwordPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(PermanentOwnerSyncPacket.TYPE, PermanentOwnerSyncPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
        registrar.playToClient(AcceptorSyncPacket.TYPE, AcceptorSyncPacket.STREAM_CODEC, ClientPayloadHandler.getInstance()::handle);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.OP_BLOCKS) {
            if (PROXY.isOperatorItemsTabEnabled()) {
                event.accept(EnigmaticItems.THE_JUDGEMENT.toStack(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                event.accept(EnigmaticItems.LOOT_GENERATOR.toStack(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                event.accept(EnigmaticItems.QUOTE_PLAYER.toStack(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            }
        } else if (event.getTab() == EnigmaticTabs.MAIN_TAB.get()) {
            tabInsert(event, EnigmaticItems.SPELLSTONE_SWORD.toStack(), EnigmaticBlocks.SPELLSTONE_TABLE.toStack());
            tabInsert(event, EnigmaticItems.INFERNAL_CINDER.toStack(), EnigmaticBlocks.INFERNAL_CINDER_SACK.toStack());
            tabInsert(event, EnigmaticItems.ASTRAL_DUST.toStack(), EnigmaticBlocks.ASTRAL_DUST_SACK.toStack());
            tabInsert(event, EnigmaticBlocks.ASTRAL_DUST_SACK.toStack(), EnigmaticBlocks.ASTRAL_GLASS.toStack());
            tabInsert(event, EnigmaticBlocks.ASTRAL_GLASS.toStack(), EnigmaticBlocks.ASTRAL_GLASS_PANE.toStack());
            tabInsert(event, EnigmaticItems.COSMIC_HEART.toStack(), EnigmaticBlocks.COSMIC_CAKE.toStack());
            tabInsert(event, EnigmaticItems.RAW_ETHERIUM.toStack(), EnigmaticBlocks.ETHERIUM_ORE.toStack(), false);
            tabInsert(event, EnigmaticItems.ETHERIUM_NUGGET.toStack(), EnigmaticBlocks.ETHERIUM_BLOCK.toStack());
            tabInsert(event, EnigmaticItems.ETHEREAL_FORGING_CHARM.toStack(), EnigmaticBlocks.ETHEREAL_LANTERN.toStack());
            tabInsert(event, EnigmaticBlocks.ETHEREAL_LANTERN.toStack(), EnigmaticBlocks.DIMENSIONAL_ANCHOR.toStack());
            tabInsert(event, EnigmaticItems.STARLIGHT_INGOT.toStack(), EnigmaticBlocks.STARLIGHT_BLOCK.toStack());
        } else if (event.getTab() == EnigmaticTabs.CURSE_TAB.get()) {
        }
    }

    private void tabInsert(BuildCreativeModeTabContentsEvent event, ItemStack existing, ItemStack newEntry) {
        tabInsert(event, existing, newEntry, true);
    }

    private void tabInsert(BuildCreativeModeTabContentsEvent event, ItemStack existing, ItemStack newEntry, boolean isAfter) {
        if (isAfter) event.insertAfter(existing, newEntry, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        else event.insertBefore(existing, newEntry, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }

    private void attributeSetup(final EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            event.add(type, EnigmaticAttributes.ETHERIUM_SHIELD);
            event.add(type, EnigmaticAttributes.PROJECTILE_DEFLECT);
            event.add(type, EnigmaticAttributes.LIFESTEAL);
            event.add(type, EnigmaticAttributes.MAGIC_PROTECTION);
        }
    }

    @SubscribeEvent
    public void onServerStarting(@NotNull ServerStartingEvent event) {
        SoulCrystal.ATTRIBUTE_DISPATCHER.clear();
        SoulArchive.initialize(event.getServer());
        CursedRing.POSSESSIONS.clear();
        NightScroll.Events.BOXES.clear();
        ScorchedCharm.EQUIP_LIST.clear();
        DesolationRing.Events.BOXES.clear();
        SoulCompass.Events.LAST_SOUL_COMPASS_UPDATE.clear();
        TheNecklace.Events.TICK_MAP.clear();
        TheCube.clearLocationCache();
        TheCube.Events.LAST_HEALTH.clear();
        ChaosElytra.Events.TICK_MAP.clear();
        ChaosElytra.Events.MOVEMENT_MAP.clear();
    }

    public void addPackFinders(final AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            IModFileInfo modFileInfo = ModList.get().getModFileById(MODID);
            if (modFileInfo == null) return;
            IModFile modFile = modFileInfo.getFile();
            PackLocationInfo locationInfo = new PackLocationInfo(
                    "enigmaticlegacyplus:3d_book_models", Component.translatable("resource.3d_book_models.title"),
                    PackSource.BUILT_IN, Optional.empty()
            );
            Path resourcePath = modFile.findResource("resourcepacks/3d_book_models");
            PackSelectionConfig config = new PackSelectionConfig(false, Pack.Position.TOP, false);
            event.addRepositorySource(consumer -> {
                Pack pack = Pack.readMetaAndCreate(locationInfo,
                        BuiltInPackSource.fromName(path -> new PathPackResources(path, resourcePath)),
                        PackType.CLIENT_RESOURCES, config);
                if (pack != null) consumer.accept(pack);
            });
            new PackSelectionConfig(false, Pack.Position.BOTTOM, false);
        }
    }
}
