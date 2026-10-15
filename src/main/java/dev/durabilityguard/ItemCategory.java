package dev.durabilityguard;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.equipment.Equippable;

/**
 * The item "types" a player can switch warnings on or off for.
 */
public enum ItemCategory {
    SWORD(Group.TOOL),
    PICKAXE(Group.TOOL),
    AXE(Group.TOOL),
    SHOVEL(Group.TOOL),
    HOE(Group.TOOL),
    SPEAR(Group.TOOL),
    MACE(Group.TOOL),
    TRIDENT(Group.TOOL),
    BOW(Group.TOOL),
    CROSSBOW(Group.TOOL),
    SHEARS(Group.TOOL),
    FISHING_ROD(Group.TOOL),
    FLINT_AND_STEEL(Group.TOOL),
    BRUSH(Group.TOOL),
    SHIELD(Group.TOOL),
    OTHER_TOOL(Group.TOOL),

    HELMET(Group.ARMOUR),
    CHESTPLATE(Group.ARMOUR),
    LEGGINGS(Group.ARMOUR),
    BOOTS(Group.ARMOUR),
    ELYTRA(Group.ARMOUR),
    OTHER_ARMOUR(Group.ARMOUR);

    public enum Group { TOOL, ARMOUR }

    public final Group group;

    ItemCategory(Group group) {
        this.group = group;
    }

    public String key() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("durabilityguard.category." + key());
    }

    public static ItemCategory of(ItemStack stack) {
        Item item = stack.getItem();

        if (item == Items.ELYTRA) return ELYTRA;
        if (item == Items.SHIELD) return SHIELD;

        // Wearables are identified by the slot they equip into.
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null) {
            EquipmentSlot slot = equippable.slot();
            if (slot == EquipmentSlot.HEAD) return HELMET;
            if (slot == EquipmentSlot.CHEST) return CHESTPLATE;
            if (slot == EquipmentSlot.LEGS) return LEGGINGS;
            if (slot == EquipmentSlot.FEET) return BOOTS;
            return OTHER_ARMOUR;
        }

        // Tags also pick up modded tools that are tagged correctly.
        if (stack.is(ItemTags.SWORDS)) return SWORD;
        if (stack.is(ItemTags.PICKAXES)) return PICKAXE;
        if (stack.is(ItemTags.AXES)) return AXE;
        if (stack.is(ItemTags.SHOVELS)) return SHOVEL;
        if (stack.is(ItemTags.HOES)) return HOE;

        if (item == Items.MACE) return MACE;
        if (item == Items.TRIDENT) return TRIDENT;
        if (item == Items.BOW) return BOW;
        if (item == Items.CROSSBOW) return CROSSBOW;
        if (item == Items.SHEARS) return SHEARS;
        if (item == Items.FISHING_ROD) return FISHING_ROD;
        if (item == Items.FLINT_AND_STEEL) return FLINT_AND_STEEL;
        if (item == Items.BRUSH) return BRUSH;

        String path = BuiltInRegistries.ITEM.getKey(item).getPath();
        if (path.endsWith("_spear") || path.equals("spear")) return SPEAR;

        return OTHER_TOOL;
    }
}
