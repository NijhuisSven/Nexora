package wtf.svnex.discord.listeners;

import wtf.svnex.Nexora;
import wtf.svnex.core.database.service.registry.EntityServiceRegistry;
import wtf.svnex.discord.services.DiscordService;
import wtf.svnex.discord.services.RoleSyncService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {

    private final DiscordService discordService = EntityServiceRegistry.get(DiscordService.class);
    private final RoleSyncService roleSyncService;

    public JoinListener(RoleSyncService roleSyncService) {
        this.roleSyncService = roleSyncService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        discordService.byUuid(event.getPlayer().getUniqueId())
                .doOnSuccess(entity -> {
                    if (entity == null) return;
                    roleSyncService.syncRoles(entity.uuid, entity.discordId);
                })
                .doOnError(throwable -> Nexora.logger().error(
                        "Couldn't sync roles on join for: {}", event.getPlayer().getUniqueId(), throwable
                ))
                .subscribe();
    }

}
