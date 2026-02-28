package wtf.svnex.core.database.service.registry;

import com.mongodb.reactivestreams.client.MongoCollection;
import com.mongodb.reactivestreams.client.MongoDatabase;
import wtf.svnex.core.database.annotation.ServiceMetadata;
import wtf.svnex.core.database.service.EntityService;
import lombok.SneakyThrows;

import java.lang.reflect.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public record EntityServiceRegistry(MongoDatabase database) {

    private static final Map<Class<?>, Object> services = new ConcurrentHashMap<>();

    @SneakyThrows
    public <T> void register(Class<T> clazz) {
        if (Modifier.isAbstract(clazz.getModifiers())) return;
        if (EntityService.class.getSuperclass().equals(clazz)) {
            throw new IllegalArgumentException(clazz.getName() + " does not extend EntityService");
        }

        Type entity = ((ParameterizedType) clazz.getGenericSuperclass()).getActualTypeArguments()[0];
        Class<?> entityClass = (Class<?>) entity;
        String collectionName = entity.getTypeName();

        if (clazz.isAnnotationPresent(ServiceMetadata.class)) {
            ServiceMetadata annotation = clazz.getAnnotation(ServiceMetadata.class);
            collectionName = annotation.collectionName();
        }

        Constructor<T> constructor = clazz.getDeclaredConstructor();
        constructor.setAccessible(true);
        MongoCollection<?> collection = database.getCollection(collectionName, entityClass);
        T service = constructor.newInstance();

        Field entities = clazz.getField("entities");
        entities.setAccessible(true);
        entities.set(service, collection);

        services.put(clazz, service);
    }

    @SneakyThrows
    public void init() {
        for (Map.Entry<Class<?>, Object> entry : services.entrySet()) {
            Method initMethod = entry.getKey().getMethod("init");
            initMethod.setAccessible(true);
            initMethod.invoke(entry.getValue());
        }
    }

    @SuppressWarnings("unchecked")
    public static <S> S get(Class<S> serviceClass) {
        Object service = services.get(serviceClass);
        if (service == null) throw new IllegalStateException("Service not registered: " + serviceClass.getName());
        return (S) service;
    }

}
