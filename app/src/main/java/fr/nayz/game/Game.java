package fr.nayz.game;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import fr.nayz.game.commands.DuelCommand;
import fr.nayz.game.duel.Duel;
import fr.nayz.game.events.PlayerQuitEvent;
import fr.nayz.game.gui.GameGUI;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;

public class Game extends JavaPlugin {
    private Map<UUID, Duel> duels;
    private static Game instance;

    @Override
    public void onEnable() {
        instance = this;

        duels = new HashMap<>();

        // Events
        Bukkit.getPluginManager().registerEvents(new GameGUI(), this);
        Bukkit.getPluginManager().registerEvents(new PlayerQuitEvent(), this);

        // Commands
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            commands.registrar().register(DuelCommand.getCommandNode());
        });

        Bukkit.getLogger().info("PierreFeuilleCiseaux activé!");
    }

    @Override
    public void onDisable() {
        Bukkit.getLogger().info("PierreFeuilleCiseaux désactivé!");
    }

    public Map<UUID, Duel> getDuels() {
        return duels;
    }

    public static Game getInstance() {
        return instance;
    }
}
