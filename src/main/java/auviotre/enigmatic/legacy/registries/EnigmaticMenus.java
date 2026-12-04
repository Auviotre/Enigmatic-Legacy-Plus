package auviotre.enigmatic.legacy.registries;

import auviotre.enigmatic.legacy.EnigmaticLegacy;
import auviotre.enigmatic.legacy.contents.gui.AntiqueBagContainerMenu;
import auviotre.enigmatic.legacy.contents.gui.LoreInscriberMenu;
import auviotre.enigmatic.legacy.contents.gui.NecklaceMenu;
import auviotre.enigmatic.legacy.contents.gui.SpellstoneTableMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EnigmaticMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EnigmaticLegacy.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<LoreInscriberMenu>> LORE_INSCRIBER_MENU = MENUS.register("lore_inscriber", () -> IMenuTypeExtension.create(LoreInscriberMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<AntiqueBagContainerMenu>> ANTIQUE_BAG_MENU = MENUS.register("antique_bag", () -> IMenuTypeExtension.create(AntiqueBagContainerMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<SpellstoneTableMenu>> SPELLSTONE_TABLE_MENU = MENUS.register("spellstone_table", () -> IMenuTypeExtension.create(SpellstoneTableMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<NecklaceMenu>> NECKLACE_MENU = MENUS.register("the_necklace", () -> IMenuTypeExtension.create(NecklaceMenu::new));
}
