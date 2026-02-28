package wtf.svnex.discord.services;

import com.mongodb.client.model.Filters;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import wtf.svnex.core.database.annotation.ServiceMetadata;
import wtf.svnex.core.database.service.CachedEntityService;
import wtf.svnex.discord.entities.DiscordEntity;
import wtf.svnex.discord.objects.DiscordInfo;
import wtf.svnex.discord.objects.DiscordLinkRequest;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@ServiceMetadata(collectionName = "discord_users")
public class DiscordService extends CachedEntityService<DiscordEntity, UUID> {

    private final Map<Integer, DiscordLinkRequest> pendingRequests = new ConcurrentHashMap<>();

    public Mono<DiscordEntity> byUuid(UUID uuid) {
        DiscordEntity cachedEntity = cache.get(uuid);
        if (cachedEntity != null) return Mono.just(cachedEntity);

        var filter = Filters.eq("_id", uuid);

        return Mono.from(entities.find(filter))
                .doOnNext(entity -> cache.put(entity.uuid, entity));
    }

    public Mono<DiscordEntity> byDiscordId(long discordId) {
        DiscordEntity cachedEntity = cache.values().stream()
                .filter(entity -> entity.discordId == discordId)
                .findAny()
                .orElse(null);
        if (cachedEntity != null) return Mono.just(cachedEntity);

        var filter = Filters.eq("discordId", discordId);

        return Mono.from(entities.find(filter))
                .doOnNext(entity -> {
                    if (entity != null) cache.put(entity.uuid, entity);
                });
    }

    public Mono<UpdateResult> createLink(UUID uuid, DiscordInfo discordInfo) {
        DiscordEntity discordEntity = new DiscordEntity(
                uuid,
                discordInfo.id(),
                Instant.now()
        );

        return save(discordEntity)
                .doOnSuccess(_ -> cache.put(uuid, discordEntity));
    }

    public Mono<DeleteResult> removeLink(UUID uuid) {
        var filter = Filters.eq("_id", uuid);
        return Mono.from(entities.deleteOne(filter))
                .doOnSuccess(_ -> cache.remove(uuid));
    }

    public DiscordLinkRequest createRequest(UUID uuid, String username) {
        pendingRequests.values().removeIf(req -> req.uuid().equals(uuid));

        int code = ThreadLocalRandom.current().nextInt(10000, 99999);
        while (pendingRequests.containsKey(code)) {
            code = ThreadLocalRandom.current().nextInt(10000, 99999);
        }

        DiscordLinkRequest request = new DiscordLinkRequest(
                uuid, username, code, Instant.now().plus(Duration.ofMinutes(5))
        );
        pendingRequests.put(code, request);
        return request;
    }

    public DiscordLinkRequest consumeRequest(int code) {
        DiscordLinkRequest request = pendingRequests.remove(code);
        if (request == null || request.isExpired()) {
            if (request != null) pendingRequests.remove(code);
            return null;
        }
        return request;
    }

    public void cleanupExpiredRequests() {
        Iterator<Map.Entry<Integer, DiscordLinkRequest>> it = pendingRequests.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue().isExpired()) it.remove();
        }
    }

}
