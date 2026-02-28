package wtf.svnex.utils;

import wtf.svnex.Nexora;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.function.Consumer;

@UtilityClass
public class FoliaUtils {

    public void run(Player player, Consumer<ScheduledTask> action) {
        player.getScheduler().run(Nexora.plugin(), action, null);
    }

    public void runAtFixedRate(Player player, Consumer<ScheduledTask> action, long delay, long period) {
        player.getScheduler().runAtFixedRate(Nexora.plugin(), action, null, delay, period);
    }

    public void runGlobal(Consumer<ScheduledTask> action) {
        Bukkit.getGlobalRegionScheduler().run(Nexora.plugin(), action);
    }

    public void runRegion(Location location, Consumer<ScheduledTask> action) {
        Bukkit.getRegionScheduler().run(Nexora.plugin(), location, action);
    }

}
