package wtf.svnex.discord.bot;

import wtf.svnex.Nexora;
import wtf.svnex.core.database.service.registry.EntityServiceRegistry;
import wtf.svnex.discord.objects.DiscordInfo;
import wtf.svnex.discord.objects.DiscordLinkRequest;
import wtf.svnex.discord.services.DiscordService;
import wtf.svnex.discord.services.RoleSyncService;
import wtf.svnex.utils.FoliaUtils;
import wtf.svnex.utils.chat.ChatUtils;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.OnlineStatus;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class NexoraDiscordBot extends ListenerAdapter {

    private JDA jda;
    private RoleSyncService roleSyncService;
    private final DiscordService discordService = EntityServiceRegistry.get(DiscordService.class);

    public JDA start(String token, long guildId) {
        try {
            jda = JDABuilder.createLight(token, GatewayIntent.GUILD_MEMBERS)
                    .setStatus(OnlineStatus.DO_NOT_DISTURB)
                    .setActivity(Activity.playing("Syncing roles!"))
                    .addEventListeners(this)
                    .build()
                    .awaitReady();
            
            jda.upsertCommand(
                    Commands.slash("link", "Link your Discord account to Minecraft")
                            .addOption(OptionType.STRING, "code", "The code from /link in-game", true)
            ).queue();

            Nexora.logger().info("Discord bot connected as {}", jda.getSelfUser().getName());
            return jda;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Discord bot startup interrupted", e);
        }
    }

    public void setRoleSyncService(RoleSyncService roleSyncService) {
        this.roleSyncService = roleSyncService;
    }

    public void shutdown() {
        if (jda != null) {
            jda.shutdown();
            Nexora.logger().info("Discord bot shut down");
        }
    }

    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {
        if (!event.getName().equals("link")) return;

        OptionMapping codeOption = event.getOption("code");
        if (codeOption == null) {
            event.reply("Please provide a code.").setEphemeral(true).queue();
            return;
        }

        int code;
        try {
            code = Integer.parseInt(codeOption.getAsString());
        } catch (NumberFormatException e) {
            event.reply("Invalid code format. Please enter the numeric code from `/link` in-game.")
                    .setEphemeral(true).queue();
            return;
        }

        event.deferReply(true).queue();

        long discordId = event.getUser().getIdLong();

        discordService.byDiscordId(discordId)
                .doOnSuccess(existing -> {
                    if (existing != null) {
                        event.getHook().sendMessage("Your Discord account is already linked to a Minecraft account.")
                                .setEphemeral(true).queue();
                        return;
                    }

                    DiscordLinkRequest request = discordService.consumeRequest(code);
                    if (request == null) {
                        event.getHook().sendMessage("Invalid or expired code. Please run `/link` in-game to get a new code.")
                                .setEphemeral(true).queue();
                        return;
                    }

                    DiscordInfo info = new DiscordInfo(
                            discordId,
                            event.getUser().getName(),
                            event.getUser().getEffectiveName()
                    );

                    discordService.createLink(request.uuid(), info)
                            .doOnSuccess(_ -> {
                                event.getHook().sendMessage(
                                        "Successfully linked to Minecraft account **" + request.username() + "**!"
                                ).setEphemeral(true).queue();

                                Player player = Bukkit.getPlayer(request.uuid());
                                if (player != null && player.isOnline()) {
                                    FoliaUtils.run(player, _ -> player.sendMessage(ChatUtils.prefixed(
                                            "<success>Je account is gekoppeld aan Discord (<secondary>" + event.getUser().getName() + "</secondary>)!"
                                    )));
                                }

                                if (roleSyncService != null) {
                                    roleSyncService.syncRoles(request.uuid(), discordId);
                                }
                            })
                            .doOnError(throwable -> {
                                Nexora.logger().error("Failed to create link for {} -> {}",
                                        request.uuid(), discordId, throwable);
                                event.getHook().sendMessage("Something went wrong while linking. Please try again.")
                                        .setEphemeral(true).queue();
                            })
                            .subscribe();
                })
                .doOnError(throwable -> {
                    Nexora.logger().error("Failed to check existing link for discord id {}", discordId, throwable);
                    event.getHook().sendMessage("Something went wrong. Please try again.")
                            .setEphemeral(true).queue();
                })
                .subscribe();
    }

}
