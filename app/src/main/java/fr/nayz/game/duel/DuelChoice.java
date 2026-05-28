package fr.nayz.game.duel;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import fr.nayz.game.utils.ItemBuilder;

public enum DuelChoice {
    ROCK("Pierre", new ItemBuilder(Material.STONE).name("§8§lPierre").build()),
    PAPER("Feuille", new ItemBuilder(Material.PAPER).name("§a§lFeuille").build()),
    SCISSORS("Ciseaux", new ItemBuilder(Material.SHEARS).name("§f§lCiseaux").build());

    private String name;
    private ItemStack item;

    DuelChoice(String name, ItemStack item) {
        this.name = name;
        this.item = item;
    }

    public String getName() {
        return name;
    }

    public ItemStack getItem() {
        return item;
    }

    public static DuelChoice fromItem(ItemStack item) {
        for (DuelChoice choice : values()) {
            if (choice.getItem().isSimilar(item)) {
                return choice;
            }
        }

        return null;
    }
}
