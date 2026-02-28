package wtf.svnex.discord.objects;

import java.time.Instant;
import java.util.UUID;

public record DiscordLinkRequest(UUID uuid, String username, int code, Instant expiresAt) {

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

}
