package auviotre.enigmatic.legacy.contents.loot.modifiers;

import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.List;
import java.util.function.Supplier;

public class SpecialLootModifier extends LootModifier {
    public static final Supplier<MapCodec<SpecialLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, SpecialLootModifier::new))
    );

    public static final List<ResourceLocation> SUSPICIOUS_TABLES = ImmutableList.of(
            BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY.location(),
            BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY.location(),
            BuiltInLootTables.OCEAN_RUIN_COLD_ARCHAEOLOGY.location(),
            BuiltInLootTables.OCEAN_RUIN_WARM_ARCHAEOLOGY.location(),
            BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_COMMON.location(),
            BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_RARE.location()
    );

    public SpecialLootModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> list, LootContext context) {
        if (list.isEmpty()) return list;
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
        BlockState blockState = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (entity instanceof ServerPlayer player) {
            CompoundTag data = EnigmaticHandler.getPersistedData(player);
            if (!data.contains("LootedArchitectEye") && context.getQueriedLootTableId().getPath().startsWith("chests/")) {
                data.putBoolean("LootedArchitectEye", true);
                list.set(0, EnigmaticItems.ENIGMATIC_EYE.toStack());
            }

            if (!data.contains("LootedTheNecklace") && player.experienceLevel > 30 && context.getQueriedLootTableId().getPath().startsWith("chests/")) {
                data.putBoolean("LootedTheNecklace", true);
                list.set(0, EnigmaticItems.THE_NECKLACE.toStack());
            }

            if (entity.level().dimension().equals(Level.NETHER) && context.getQueriedLootTableId().getPath().startsWith("chests/") && !data.getBoolean("LootedHellBladeCharm")) {
                if (data.getFloat("HellPoint") > 100.0F) {
                    list.set(0, EnigmaticItems.HELL_BLADE_CHARM.toStack());
                    data.putBoolean("LootedHellBladeCharm", true);
                    data.remove("HellPoint");
                }
            }

            if (SUSPICIOUS_TABLES.stream().anyMatch(table -> table.equals(context.getQueriedLootTableId()))) {
                if (context.getRandom().nextFloat() < 0.08F) {
                    list.clear();
                    float value = context.getRandom().nextFloat();
                    if (value < 0.05F) list.add(EnigmaticItems.SPELLSTONE_DEBRIS.toStack());
                    else if (value < 0.25F) list.add(EnigmaticItems.EARTH_HEART.toStack());
                    else list.add(EnigmaticItems.EARTH_HEART_FRAGMENT.toStack());
                }
            }

            if (blockState != null && origin != null && entity.level().dimension().equals(Level.NETHER) && blockState.is(Blocks.SOUL_SOIL)) {
                boolean flag = entity.level().getBiome(BlockPos.containing(origin)).is(Biomes.SOUL_SAND_VALLEY);
                if (flag && context.getRandom().nextFloat() < 0.006F) {
                    list.clear();
                    list.add(EnigmaticItems.ILLUSION_LANTERN.toStack());
                }
            }
        }
        return list;
    }

    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
