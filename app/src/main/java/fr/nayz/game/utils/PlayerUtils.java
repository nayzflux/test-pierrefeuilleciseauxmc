package fr.nayz.game.utils;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import fr.nayz.game.Game;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;

public class PlayerUtils {
    public static void launchFireworkAnimation(Player player) {
        new BukkitRunnable() {
            int remaining = 5;

            @Override
            public void run() {
                if (player == null || !player.isOnline() || remaining <= 0) {
                    cancel();
                    return;
                }

                Firework fw = player.getWorld().spawn(player.getLocation().add(0, 1, 0), Firework.class);
                FireworkMeta meta = fw.getFireworkMeta();
                FireworkEffect effect = FireworkEffect.builder()
                        .withColor(Color.fromRGB(255, 150, 0))
                        .withFade(Color.fromRGB(255, 255, 255))
                        .with(FireworkEffect.Type.BALL)
                        .trail(true)
                        .flicker(false)
                        .build();
                meta.addEffect(effect);
                meta.setPower(1);
                fw.setFireworkMeta(meta);

                remaining--;
                if (remaining <= 0)
                    cancel();
            }
        }.runTaskTimer(Game.getInstance(), 0L, 6L);
    }

    public static void playSound(Player player, Sound sound) {
        player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
    }

    public static void sendTitle(Player player, String title, String subtitle) {
        player.showTitle(Title.title(Component.text(title), Component.text(subtitle)));
    }
}
