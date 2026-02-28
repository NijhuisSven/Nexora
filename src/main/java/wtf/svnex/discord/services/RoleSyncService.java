package wtf.svnex.discord.services;

import wtf.svnex.Nexora;
import wtf.svnex.core.database.service.registry.EntityServiceRegistry;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.node.types.InheritanceNode;
import org.bukkit.Bukkit;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class RoleSyncService {

    private final JDA jda;
    private final Map<Long, String> roleMapping;
    private final long guildId;

    public RoleSyncService(JDA jda, Map<Long, String> roleMapping, long guildId) {
        this.jda = jda;
        this.roleMapping = roleMapping;
        this.guildId = guildId;
    }

    public void startPeriodicSync() {
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(Nexora.plugin(), _ -> syncAllOnlinePlayers(),
                20L * 60, 20L * 60);
        Nexora.logger().info("Synced!");
    }

    private void syncAllOnlinePlayers() {
        var discordService = EntityServiceRegistry.get(DiscordService.class);

        for (var player : Bukkit.getOnlinePlayers()) {
            discordService.byUuid(player.getUniqueId())
                    .doOnSuccess(entity -> {
                        if (entity != null) {
                            syncRoles(entity.uuid, entity.discordId);
                        }
                    })
                    .doOnError(throwable -> Nexora.logger().error(
                            "Periodic sync failed for: {}", player.getUniqueId(), throwable
                    ))
                    .subscribe();
        }
    }

    public void syncRoles(UUID uuid, long discordId) {
        Guild guild = jda.getGuildById(guildId);
        if (guild == null) {
            Nexora.logger().warn("Guild with id {} not found, skipping role sync", guildId);
            return;
        }

        guild.retrieveMemberById(discordId).queue(
                member -> applyRoles(uuid, member),
                failure -> Nexora.logger().warn("Could not retrieve member {} for role sync: {}",
                        discordId, failure.getMessage())
        );
    }

    private void applyRoles(UUID uuid, Member member) {
        var luckPerms = LuckPermsProvider.get();

        luckPerms.getUserManager().loadUser(uuid).thenAcceptAsync(user -> {
            Set<Long> memberRoleIds = member.getRoles().stream()
                    .map(Role::getIdLong)
                    .collect(Collectors.toSet());

            boolean modified = false;

            for (Map.Entry<Long, String> entry : roleMapping.entrySet()) {
                long discordRoleId = entry.getKey();
                String luckPermsGroup = entry.getValue();

                InheritanceNode node = InheritanceNode.builder(luckPermsGroup).build();
                boolean hasDiscordRole = memberRoleIds.contains(discordRoleId);
                boolean hasLpGroup = user.data().toCollection().stream()
                        .anyMatch(n -> n.equals(node));

                if (hasDiscordRole && !hasLpGroup) {
                    user.data().add(node);
                    modified = true;
                } else if (!hasDiscordRole && hasLpGroup) {
                    user.data().remove(node);
                    modified = true;
                }
            }

            if (modified) {
                luckPerms.getUserManager().saveUser(user);
                Nexora.logger().info("Synced roles for {} (Discord: {})", uuid, member.getUser().getName());
            }
        });
    }

}
