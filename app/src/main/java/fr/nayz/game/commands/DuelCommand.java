package fr.nayz.game.commands;

import org.bukkit.entity.Player;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;

import fr.nayz.game.Game;
import fr.nayz.game.duel.Duel;
import fr.nayz.game.gui.GameGUI;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.Component;

public class DuelCommand {
    public static LiteralCommandNode<CommandSourceStack> getCommandNode() {
        return Commands.literal("duel")
                .requires(s -> s.getExecutor() instanceof Player) // Seuls les joueurs peuvent exécuter cette commande
                .then(
                        Commands.literal("bot")
                                .executes(ctx -> {
                                    Player player = (Player) ctx.getSource().getExecutor();

                                    Duel duel = new Duel(player, null);
                                    Game.getInstance().getDuels().put(player.getUniqueId(), duel);

                                    Component confirmationMessage = Component
                                            .text("§aVous avez défié un bot en duel!");
                                    player.sendMessage(confirmationMessage);

                                    GameGUI.open(player);
                                    return Command.SINGLE_SUCCESS;
                                }))
                .then(
                        Commands.argument("player", ArgumentTypes.player())
                                .executes(ctx -> {
                                    PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player",
                                            PlayerSelectorArgumentResolver.class);
                                    Player opponent = targetResolver.resolve(ctx.getSource()).getFirst();

                                    Player player = (Player) ctx.getSource().getExecutor();

                                    if (opponent == null) {
                                        player.sendMessage(Component
                                                .text("§cAucun joueur trouvé avec ce nom ou ce sélecteur!"));
                                        return Command.SINGLE_SUCCESS;
                                    }

                                    if (opponent.equals(player)) {
                                        player.sendMessage(Component
                                                .text("§cVous ne pouvez pas vous défier vous-même!"));
                                        return Command.SINGLE_SUCCESS;
                                    }

                                    Duel duel = new Duel(player, opponent);

                                    // Enregistrer le duel pour les deux joueurs
                                    Game.getInstance().getDuels().put(player.getUniqueId(), duel);
                                    Game.getInstance().getDuels().put(opponent.getUniqueId(), duel);

                                    // Envoyer un message de confirmation au joueur qui a lancé la commande
                                    Component confirmationMessage = Component
                                            .text("§aVous avez défié §f" + opponent.getName() + " §aen duel!");

                                    player.sendMessage(confirmationMessage);

                                    // Envoyer un message au joueur défié
                                    Component duelMessage = Component.text("§eVous avez été défié en duel par "
                                            + player.getName());

                                    opponent.sendMessage(duelMessage);

                                    // Ouvrir l'interface de jeu pour les deux joueurs
                                    GameGUI.open(player);
                                    GameGUI.open(opponent);

                                    return Command.SINGLE_SUCCESS;
                                })).build();
    }
}