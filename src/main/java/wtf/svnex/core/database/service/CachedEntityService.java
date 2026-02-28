package wtf.svnex.core.database.service;

import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.conversions.Bson;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public abstract class CachedEntityService<E, I> extends EntityService<E> {

    protected final Map<I, E> cache = new ConcurrentHashMap<>();

    public Mono<E> find(I id) {
        var publisher = entities.find(filter(id)).first();
        return Mono.from(publisher).doOnSuccess(entity -> cache.put(id, entity));
    }

    public Optional<E> cacheFind(I id) {
        return Optional.ofNullable(cache.get(id));
    }

    @SuppressWarnings("unchecked")
    public Flux<E> findAll() {
        return Flux.from(entities.find())
                .doOnNext(entity -> {
                    try {
                        I id = (I) idField.get(entity);
                        cache.put(id, entity);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    public List<E> syncFindAll() {
        return new ArrayList<>(cache.values());
    }

    public Mono<BulkWriteResult> saveAll() {
        List<ReplaceOneModel<E>> writes = new ArrayList<>();
        ReplaceOptions options = new ReplaceOptions().upsert(true);

        cache.forEach((id, entity) -> writes.add(new ReplaceOneModel<>(filter(id), entity, options)));
        if (writes.isEmpty()) return Mono.empty();
        return Mono.from(entities.bulkWrite(writes));
    }

    public void invalidateCache(I id) {
        cache.remove(id);
    }

    protected Bson filter(I id) {
        return Filters.eq("_id", id);
    }

}
