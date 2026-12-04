package auviotre.enigmatic.legacy.contents.gui;

import auviotre.enigmatic.legacy.contents.item.legacy.TheNecklace;
import auviotre.enigmatic.legacy.registries.EnigmaticComponents;
import auviotre.enigmatic.legacy.registries.EnigmaticMenus;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.List;

public class NecklaceMenu extends AbstractContainerMenu {
    public final Player player;
    private final ContainerLevelAccess access;

    public NecklaceMenu(int syncID, Inventory inventory, FriendlyByteBuf buf) {
        this(syncID, inventory, ContainerLevelAccess.create(inventory.player.level(), inventory.player.blockPosition()));
    }

    protected NecklaceMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(EnigmaticMenus.NECKLACE_MENU.get(), id);

        this.access = access;
        this.player = inventory.player;

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int k = 0; k < 9; ++k) {
            if (k == this.player.getInventory().selected) {
                this.addSlot(new Slot(inventory, k, 8 + k * 18, 142) {
                    public boolean mayPickup(Player playerIn) {
                        return false;
                    }

                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }
                });
            } else this.addSlot(new Slot(inventory, k, 8 + k * 18, 142));
        }

        this.addSlot(new Slot(inventory, this.player.getInventory().selected, 26, 35) {
            public boolean mayPickup(Player playerIn) {
                return false;
            }

            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    public ItemStack getNecklace() {
        return this.getSlot(this.slots.size() - 1).getItem();
    }

    public boolean clickMenuButton(Player player, int id) {
        if (id >= 0 && id < 3) {
            ItemStack necklace = getNecklace();
            TheNecklace.Info info = TheNecklace.Info.get(necklace);
            List<Integer> effects = new ArrayList<>(info.effects());
            effects.add(info.choices().get(id));
            necklace.set(EnigmaticComponents.NECKLACE_INFO, TheNecklace.Info.of(info.level() + 1, info.exp(), effects, List.of()));
            Rarity[] rarities = Rarity.values();
            necklace.set(DataComponents.RARITY, rarities[Math.clamp(info.level() + 1, 0, rarities.length - 1)]);
            necklace.set(EnigmaticComponents.BOOLEAN, false);
            return true;
        }
        return false;
    }

    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    public boolean stillValid(Player player) {
        return true;
    }

    public static class Provider implements MenuProvider {
        private final Component name;

        public Provider(Component name) {
            this.name = name;
        }

        public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
            return new NecklaceMenu(id, inventory, ContainerLevelAccess.create(inventory.player.level(), inventory.player.blockPosition()));
        }

        public Component getDisplayName() {
            return this.name;
        }
    }
}
