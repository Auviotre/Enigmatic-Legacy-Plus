package auviotre.enigmatic.legacy.contents.item.combat;

import auviotre.enigmatic.legacy.api.item.IItemHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

public class BlazingChestplate extends Item implements Equipable {
    public BlazingChestplate() {
        super(IItemHelper.singleProperties().fireResistant().rarity(Rarity.RARE));
    }

    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.CHEST;
    }

    public int getEnchantmentValue(ItemStack stack) {
        return 17;
    }

    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        ResourceLocation location = ResourceLocation.withDefaultNamespace("armor.chestplate");
        builder.add(Attributes.ARMOR, new AttributeModifier(location, 5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST);
        builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(location, 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST);
        builder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(location, 0.05, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST);
        builder.add(Attributes.BURNING_TIME, new AttributeModifier(location, -0.1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST);
        return builder.build();
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return this.swapWithEquipmentSlot(this, level, player, hand);
    }
}
