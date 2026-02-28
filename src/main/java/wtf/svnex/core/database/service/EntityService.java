package wtf.svnex.core.database.service;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.reactivestreams.client.MongoCollection;
import lombok.SneakyThrows;
import org.bson.codecs.pojo.annotations.BsonId;
import reactor.core.publisher.Mono;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;

public abstract class EntityService<E> {

    public MongoCollection<E> entities;
    protected Field idField;

    @SuppressWarnings("unchecked")
    public EntityService() {
        Class<E> entity = (Class<E>) ((ParameterizedType) getClass()
                .getGenericSuperclass())
                .getActualTypeArguments()[0];

        for (Field field : entity.getDeclaredFields()) {
            if (field.isAnnotationPresent(BsonId.class)) {
                field.setAccessible(true);
                idField = field;
                break;
            }
        }

        if (idField == null)
            throw new RuntimeException("BsonId not found on " + entity.getName());
    }

    public void init() {}

    @SneakyThrows
    public Mono<UpdateResult> save(E entity) {
        var filter = Filters.eq("_id", idField.get(entity));
        var options = new ReplaceOptions()
                .upsert(true);
        return Mono.from(entities.replaceOne(filter, entity, options));
    }

}
