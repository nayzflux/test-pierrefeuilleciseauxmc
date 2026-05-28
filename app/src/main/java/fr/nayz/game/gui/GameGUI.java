package fr.nayz.game.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import fr.nayz.game.Game;
import fr.nayz.game.duel.Duel;
import fr.nayz.game.duel.DuelChoice;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class GameGUI implements Listener {
    public static Component getTitle(Player player) {
        Duel duel = Game.getInstance().getDuels().get(player.getUniqueId());

        if (duel == null) {
            return Component.text("Pierre-Feuille-Ciseaux | Duel").color(NamedTextColor.GOLD).decoration(TextDecoration.BOLD, true);
        }

        Player opponent = duel.getOpponent(player);

        String opponentName = opponent == null ? "Bot" : opponent.getName();

        Component title = Component.text("Pierre-Feuille-Ciseaux | Duel VS " + opponentName)
                .color(NamedTextColor.GOLD)
                .decoration(TextDecoration.BOLD, true);

        return title;
    }

    public static void open(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 9, getTitle(player));

        inventory.setItem(2, DuelChoice.ROCK.getItem());
        inventory.setItem(4, DuelChoice.PAPER.getItem());
        inventory.setItem(6, DuelChoice.SCISSORS.getItem());

        player.openInventory(inventory);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Component title = event.getView().title();

        if (!(event.getWhoClicked() instanceof Player player))
            return;

        if (!title.equals(getTitle(player)))
            return;

        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();

        if (clickedItem == null || clickedItem.getType() == Material.AIR)
            return;

        Duel duel = Game.getInstance().getDuels().get(player.getUniqueId());

        if (duel == null) {
            player.sendMessage(Component.text("Vous n'êtes pas dans un duel !").color(NamedTextColor.RED));
            return;
        }

        switch (clickedItem.getType()) {
            case STONE -> {
                player.sendMessage(Component.text("Vous avez choisi Pierre !").color(NamedTextColor.GREEN));
                duel.play(player, DuelChoice.ROCK);
            }
            case PAPER -> {
                player.sendMessage(Component.text("Vous avez choisi Feuille !").color(NamedTextColor.GREEN));
                duel.play(player, DuelChoice.PAPER);
            }
            case SHEARS -> {
                player.sendMessage(Component.text("Vous avez choisi Ciseaux !").color(NamedTextColor.GREEN));
                duel.play(player, DuelChoice.SCISSORS);
            }
            default -> {
                player.sendMessage(Component.text("Choix invalide!").color(NamedTextColor.RED));
                return;
            }
        }

        player.closeInventory();
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Component title = event.getView().title();

        if (!(event.getPlayer() instanceof Player player))
            return;

        if (!title.equals(getTitle(player)))
            return;

        Duel duel = Game.getInstance().getDuels().get(event.getPlayer().getUniqueId());

        if (duel != null) {
            if (duel.hasPlayed(player) || duel.isFinished())
                return;
            duel.leave(player, false);
        }
    }
}
