package wtf.svnex.discord.commands;

import wtf.svnex.Nexora;
import wtf.svnex.core.database.service.registry.EntityServiceRegistry;
import wtf.svnex.discord.objects.DiscordLinkRequest;
import wtf.svnex.discord.services.DiscordService;
import wtf.svnex.utils.LampCommand;
import wtf.svnex.utils.chat.ChatUtils;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;

public class LinkCommand implements LampCommand {

    private final DiscordService discordService = EntityServiceRegistry.get(DiscordService.class);

    @Command("link")
    public void linkCommand(Player player) {
        discordService.byUuid(player.getUniqueId())
                .doOnSuccess(entity -> {
                    if (entity != null) {
                        player.sendMessage(ChatUtils.prefixed("<danger>You already connected your discord account!"));
                        return;
                    }

                    DiscordLinkRequest linkRequest = discordService.createRequest(
                            player.getUniqueId(), player.getName()
                    );
                    player.sendMessage(ChatUtils.prefixed(
                            "<primary>Use <secondary>/link " + linkRequest.code() + "</secondary> to link your discord account."
                    ));
                    player.sendMessage(ChatUtils.prefixed(
                            "<primary>The code expires in <secondary>5 minutes</secondary></primary>."
                    ));
                })
                .doOnError(throwable -> {
                    Nexora.logger().error("Couldn't fetch discord entity for: {}", player.getUniqueId(), throwable);
                    player.sendMessage(ChatUtils.prefixed("<danger>Something went wrong..."));
                })
                .subscribe();
    }

    @Command("unlink")
    public void unlinkCommand(Player player) {
        discordService.byUuid(player.getUniqueId())
                .doOnSuccess(entity -> {
                    if (entity == null) {
                        player.sendMessage(ChatUtils.prefixed("<danger>You don't have a linked Discord account."));
                        return;
                    }

                    discordService.removeLink(player.getUniqueId())
                            .doOnSuccess(_ -> player.sendMessage(ChatUtils.prefixed(
                                    "<success>Your Discord account has been unlinked."
                            )))
                            .doOnError(throwable -> {
                                Nexora.logger().error("Couldn't unlink discord for: {}", player.getUniqueId(), throwable);
                                player.sendMessage(ChatUtils.prefixed("<danger>Something went wrong..."));
                            })
                            .subscribe();
                })
                .doOnError(throwable -> {
                    Nexora.logger().error("Couldn't fetch discord entity for: {}", player.getUniqueId(), throwable);
                    player.sendMessage(ChatUtils.prefixed("<danger>Something went wrong..."));
                })
                .subscribe();
    }

}
