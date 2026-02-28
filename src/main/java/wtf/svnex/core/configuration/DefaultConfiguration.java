package wtf.svnex.core.configuration;

import lombok.Data;
import lombok.Getter;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

import java.util.Map;

@Getter
@ConfigSerializable
public class DefaultConfiguration {

    @Setting("database")
    private Database database = new Database();

    @Setting("discord")
    private Discord discord = new Discord();

    @Setting("role-sync")
    private Map<Long, String> roleSync = Map.of(
            123456789L, "admin",
            987654321L, "moderator"
    );

    @ConfigSerializable @Data
    public static class Database {
        private String connectionString = "";
        private String host = "127.0.0.1";
        private int port = 27017;
        private String username = "admin";
        private String password = "password";

        public String resolveConnectionString() {
            if (connectionString != null && !connectionString.isEmpty()) {
                return connectionString;
            }
            return "mongodb://" + username + ":" + password + "@" + host + ":" + port;
        }
    }

    @ConfigSerializable @Data
    public static class Discord {
        private String token = "YOUR_BOT_TOKEN_HERE";
        private long guildId = 0L;
    }

}
