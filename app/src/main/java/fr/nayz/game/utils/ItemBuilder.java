package fr.nayz.game.utils;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.kyori.adventure.text.Component;

public class ItemBuilder {
    private final ItemStack itemStack;

    public ItemBuilder(Material material) {
        this.itemStack = new ItemStack(material);
    }

    public ItemBuilder name(String name) {
        return name(Component.text(name));
    }

    public ItemBuilder name(Component name) {
        ItemMeta itemMeta = itemStack.getItemMeta();

        if (itemMeta != null) {
            itemMeta.displayName(name);
            itemStack.setItemMeta(itemMeta);
        }

        return this;
    }

    public ItemStack build() {
        return itemStack;
    }
}