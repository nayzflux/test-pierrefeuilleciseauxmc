package fr.nayz.game.events;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import fr.nayz.game.Game;
import fr.nayz.game.duel.Duel;

public class PlayerQuitEvent implements Listener {
    @EventHandler
    public void onPlayerQuit(org.bukkit.event.player.PlayerQuitEvent event) {
        Duel duel = Game.getInstance().getDuels().get(event.getPlayer().getUniqueId());

        if (duel != null) {
            duel.leave(event.getPlayer(), true);
        }
    }
}
