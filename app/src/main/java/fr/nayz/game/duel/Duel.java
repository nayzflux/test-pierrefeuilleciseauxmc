package fr.nayz.game.duel;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import fr.nayz.game.Game;
import fr.nayz.game.utils.PlayerUtils;

public class Duel {
    private Player player1;
    private Player player2;

    private DuelChoice player1Choice;
    private DuelChoice player2Choice;

    private boolean isBot;
    private boolean isFinished;

    public Duel(Player player1, Player player2) {
        this.player1 = player1;
        this.isFinished = false;

        if (player2 == null) {
            this.isBot = true;
            this.player2 = null;
        } else {
            this.isBot = false;
            this.player2 = player2;
        }
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public DuelChoice getRandomChoice() {
        int random = (int) (Math.random() * 3);

        return switch (random) {
            case 0 -> DuelChoice.ROCK;
            case 1 -> DuelChoice.PAPER;
            case 2 -> DuelChoice.SCISSORS;
            default -> null;
        };
    }

    public void play(Player player, DuelChoice choice) {
        // Si le duel est contre un bot, le bot choisit aléatoirement
        if (isBot) {
            player2Choice = getRandomChoice();
        }

        if (player.equals(player1)) {
            player1Choice = choice;
        }

        if (player.equals(player2)) {
            player2Choice = choice;
        }

        checkWinCondition();
    }

    public void checkWinCondition() {
        if (player1Choice == null || player2Choice == null)
            return;

        this.isFinished = true;

        // Match nul
        if (player1Choice == player2Choice) {
            PlayerUtils.sendTitle(player1, "§eÉgalité !",
                    "§a" + player1Choice.getName() + " §fVS §c" + player2Choice.getName());
            PlayerUtils.playSound(player1, org.bukkit.Sound.ENTITY_VILLAGER_NO);

            if (!isBot) {
                PlayerUtils.sendTitle(player2, "§eÉgalité !",
                        "§a" + player2Choice.getName() + " §fVS §c" + player1Choice.getName());
                PlayerUtils.playSound(player2, org.bukkit.Sound.ENTITY_VILLAGER_NO);
            }

            destroy();

            return;
        }

        if ((player1Choice == DuelChoice.ROCK && player2Choice == DuelChoice.SCISSORS) ||
                (player1Choice == DuelChoice.PAPER && player2Choice == DuelChoice.ROCK) ||
                (player1Choice == DuelChoice.SCISSORS && player2Choice == DuelChoice.PAPER)) {
            // Player 1 gagne
            PlayerUtils.launchFireworkAnimation(player1);
            PlayerUtils.sendTitle(player1, "§aVictoire !",
                    "§a" + player1Choice.getName() + " §fVS §c" + player2Choice.getName());
            PlayerUtils.playSound(player1, org.bukkit.Sound.ENTITY_PLAYER_LEVELUP);

            if (!isBot) {
                PlayerUtils.sendTitle(player2, "§cDéfaite !",
                        "§a" + player2Choice.getName() + " §fVS §c" + player1Choice.getName());
                PlayerUtils.playSound(player2, org.bukkit.Sound.ENTITY_LIGHTNING_BOLT_THUNDER);
            }
        } else {
            // Player 2 gagne (ou Bot gagne)
            PlayerUtils.sendTitle(player1, "§cDéfaite !",
                    "§a" + player1Choice.getName() + " §fVS §c" + player2Choice.getName());
            PlayerUtils.playSound(player1, org.bukkit.Sound.ENTITY_LIGHTNING_BOLT_THUNDER);

            if (!isBot) {
                PlayerUtils.launchFireworkAnimation(player2);
                PlayerUtils.sendTitle(player2, "§aVictoire !",
                        "§a" + player2Choice.getName() + " §fVS §c" + player1Choice.getName());
                PlayerUtils.playSound(player2, org.bukkit.Sound.ENTITY_PLAYER_LEVELUP);
            }
        }

        destroy();
    }

    public void leave(Player player, boolean hasDisconnected) {
        this.isFinished = true;

        if (!hasDisconnected) {
            PlayerUtils.sendTitle(player, "§cDéfaite par forfait !",
                    "§7Vous a quitté le duel !");
            PlayerUtils.playSound(player, org.bukkit.Sound.ENTITY_LIGHTNING_BOLT_THUNDER);
        }

        if (player.equals(player1)) {
            if (!isBot) {
                player2.closeInventory();

                PlayerUtils.sendTitle(player2, "§aVictoire par forfait !",
                        "§7" + player1.getName() + " a quitté le duel !");
                PlayerUtils.playSound(player2, org.bukkit.Sound.ENTITY_PLAYER_LEVELUP);
            }

        } else {
            player1.closeInventory();

            PlayerUtils.sendTitle(player1, "§aVictoire par forfait !",
                    "§7" + player2.getName() + " a quitté le duel !");
            PlayerUtils.playSound(player1, org.bukkit.Sound.ENTITY_PLAYER_LEVELUP);
        }

        Bukkit.getLogger().info("Duel quitté");
        Game.getInstance().getDuels().remove(player1.getUniqueId());
        if (!isBot) {
            Game.getInstance().getDuels().remove(player2.getUniqueId());
        }
    }

    public Player getOpponent(Player player) {
        if (isBot)
            return null;

        if (player.equals(player1))
            return player2;

        if (player.equals(player2))
            return player1;

        return null;
    }

    public boolean hasPlayed(Player player) {
        if (player.equals(player1))
            return player1Choice != null;

        if (player.equals(player2))
            return player2Choice != null;

        return false;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public void destroy() {
        Game.getInstance().getDuels().remove(player1.getUniqueId());

        if (!isBot) {
            Game.getInstance().getDuels().remove(player2.getUniqueId());
        }
    }
}
