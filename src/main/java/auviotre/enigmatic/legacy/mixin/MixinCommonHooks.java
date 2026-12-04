package auviotre.enigmatic.legacy.mixin;

import auviotre.enigmatic.legacy.contents.item.legacy.TheNecklace;
import auviotre.enigmatic.legacy.handlers.EnigmaticHandler;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CommonHooks.class)
public class MixinCommonHooks {
    @Inject(method = "modifyLoot(Lnet/minecraft/resources/ResourceLocation;Lit/unimi/dsi/fastutil/objects/ObjectArrayList;Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;", at = @At("RETURN"), cancellable = true)
    private static void tickMix(ResourceLocation lootTableId, ObjectArrayList<ItemStack> generatedLoot, LootContext context, CallbackInfoReturnable<ObjectArrayList<ItemStack>> info) {
        ObjectArrayList<ItemStack> list = info.getReturnValue();
        if (list.isEmpty()) return;
        boolean flag = false;
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity instanceof ServerPlayer player) {
            ItemStack curio = TheNecklace.getNecklace(player);
            if (TheNecklace.Info.get(curio).effects().contains(4) && lootTableId != LootTableIdCondition.UNKNOWN_LOOT_TABLE && player.getMaxHealth() > player.getHealth() * 4) {
                final ObjectArrayList<ItemStack> finalList = list.clone();
                context.getResolver().get(Registries.LOOT_TABLE, ResourceKey.create(Registries.LOOT_TABLE, lootTableId)).ifPresent(tableRefer -> {
                    LootTable table = tableRefer.value();
                    table.getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), finalList::add));
                });
//                var temp = CommonHooks.modifyLoot(lootTableId, finalList, new LootContext.Builder(context).withQueriedLootTableId(LootTableIdCondition.UNKNOWN_LOOT_TABLE).create(Optional.empty()));
                ObjectArrayList<ItemStack> objects = new ObjectArrayList<>();
                for (ItemStack stack : finalList) {
                    check: {
                        for (ItemStack object : objects) {
                            if (ItemStack.isSameItem(stack, object) && object.getCount() < object.getMaxStackSize()) {
                                object.grow(stack.getCount());
                                if (object.getCount() > object.getMaxStackSize()) {
                                    int n = object.getCount() - object.getMaxStackSize();
                                    object.limitSize(object.getMaxStackSize());
                                    object.setCount(n);
                                    objects.add(stack.copyWithCount(n));
                                }
                                break check;
                            }
                        }
                        objects.add(stack.copy());
                    }
                }
                list.clear();
                list.addAll(objects);
                flag = true;
            }

            CompoundTag data = EnigmaticHandler.getPersistedData(player);
            if (!data.contains("LootedIchorBottle") && context.getQueriedLootTableId().getPath().startsWith("chests/")) {
                if (list.stream().anyMatch(stack -> stack.is(EnigmaticItems.ICHOR_BOTTLE))) {
                    data.putBoolean("LootedIchorBottle", true);
                    list.removeIf(stack -> stack.is(EnigmaticItems.ICHOR_BOTTLE));
                    ItemStack stack = EnigmaticItems.ENCHANTED_ICHOR_BOTTLE.toStack();
                    stack.set(EnigmaticComponents.BOOLEAN, true);
                    list.set(0, stack);
                    flag = true;
                }
            }

            if (list.stream().anyMatch(stack -> stack.is(EnigmaticItems.VOID_TOME)) && context.getQueriedLootTableId().getPath().startsWith("chests/")) {
                if (data.contains("LootedVoidTome")) {
                    list.removeIf(stack -> stack.is(EnigmaticItems.VOID_TOME));
                    flag = true;
                }
                data.putBoolean("LootedVoidTome", true);
            }

            if (BuiltInLootTables.END_CITY_TREASURE.location().equals(context.getQueriedLootTableId()) && EnigmaticHandler.isTheCursedOne(player)) {
                if (player.level().dimension().equals(Level.END) && !data.contains("LootedFirstEndCityChest") && list.stream().anyMatch(stack -> stack.is(EnigmaticItems.ASTRAL_FRUIT))) {
                    data.putBoolean("LootedFirstEndCityChest", true);
                    list.removeIf(stack -> stack.is(EnigmaticItems.ASTRAL_FRUIT));
                    ItemStack stack = EnigmaticItems.ENCHANTED_ASTRAL_FRUIT.toStack();
                    stack.set(EnigmaticComponents.BOOLEAN, true);
                    list.set(0, stack);
                    flag = true;
                }
            }

            if (flag) info.setReturnValue(list);
        }
    }
}
