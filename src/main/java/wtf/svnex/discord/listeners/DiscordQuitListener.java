package wtf.svnex.discord.listeners;

import wtf.svnex.core.database.service.registry.EntityServiceRegistry;
import wtf.svnex.discord.services.DiscordService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class DiscordQuitListener implements Listener {

    private final DiscordService discordService = EntityServiceRegistry.get(DiscordService.class);

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        discordService.invalidateCache(event.getPlayer().getUniqueId());
    }

}
