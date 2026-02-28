package wtf.svnex;

import wtf.svnex.core.configuration.ConfigurationLoader;
import wtf.svnex.core.configuration.DefaultConfiguration;
import wtf.svnex.core.database.Database;
import wtf.svnex.discord.bot.NexoraDiscordBot;
import wtf.svnex.discord.commands.LinkCommand;
import wtf.svnex.discord.listeners.DiscordQuitListener;
import wtf.svnex.discord.listeners.JoinListener;
import wtf.svnex.discord.services.RoleSyncService;
import lombok.Getter;
import net.dv8tion.jda.api.JDA;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.BukkitLamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public class Nexora extends JavaPlugin {

    private final static @Getter Logger logger = LoggerFactory.getLogger(Nexora.class);
    private static @Getter Nexora plugin;
    private static @Getter Database database;

    private ConfigurationLoader<DefaultConfiguration> configLoader;
    private NexoraDiscordBot discordBot;

    @Override
    public void onEnable() {
        plugin = this;

        configLoader = ConfigurationLoader.from("config.yml", DefaultConfiguration.class);

        database = new Database(configLoader.config());

        Lamp<BukkitCommandActor> lamp = BukkitLamp.builder(this).build();
        lamp.register(new LinkCommand());

        Bukkit.getPluginManager().registerEvents(new DiscordQuitListener(), this);

        DefaultConfiguration config = configLoader.config();
        String token = config.discord().token();

        if (token == null || token.equals("YOUR_BOT_TOKEN_HERE")) {
            logger.warn("");
            logger.warn("Discord bot token not configured! Set it in config.yml");
            logger.warn("");
            return;
        }

        discordBot = new NexoraDiscordBot();
        Bukkit.getAsyncScheduler().runNow(this, _ -> {
            JDA jda = discordBot.start(token, config.discord().guildId());

            RoleSyncService roleSyncService = new RoleSyncService(
                    jda, config.roleSync(), config.discord().guildId()
            );
            discordBot.setRoleSyncService(roleSyncService);
            roleSyncService.startPeriodicSync();

            Bukkit.getPluginManager().registerEvents(new JoinListener(roleSyncService), this);

            logger.info("Nexora enabled successfully");
        });
    }

    @Override
    public void onDisable() {
        if (discordBot != null) {
            discordBot.shutdown();
        }
        if (database != null) {
            database.close();
        }
    }

}
