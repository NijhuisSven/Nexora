package wtf.svnex.discord.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.codecs.pojo.annotations.BsonId;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor @AllArgsConstructor
public class DiscordEntity {

    public @BsonId UUID uuid;
    public long discordId;
    public Instant linkedSince;

}
