package wtf.svnex.core.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import com.mongodb.reactivestreams.client.MongoDatabase;
import wtf.svnex.Nexora;
import wtf.svnex.core.configuration.DefaultConfiguration;
import wtf.svnex.core.database.service.registry.EntityServiceRegistry;
import wtf.svnex.discord.services.DiscordService;
import lombok.Getter;
import org.bson.UuidRepresentation;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;

@Getter
public class Database {

    private final MongoClient mongoClient;
    private final MongoDatabase database;
    private final EntityServiceRegistry entityServiceRegistry;

    public Database(DefaultConfiguration configuration) {
        CodecRegistry codecRegistry = fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                fromProviders(PojoCodecProvider.builder()
                        .automatic(true)
                        .build()));

        MongoClientSettings settings = MongoClientSettings.builder()
                .codecRegistry(codecRegistry)
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .applyConnectionString(new ConnectionString(configuration.database().resolveConnectionString()))
                .build();

        this.mongoClient = MongoClients.create(settings);
        this.database = mongoClient.getDatabase("nexora");
        this.entityServiceRegistry = new EntityServiceRegistry(database);

        entityServiceRegistry.register(DiscordService.class);

        entityServiceRegistry.init();

        Nexora.logger().info("MongoDB connection established successfully");
    }

    public void close() {
        if (mongoClient != null) {
            mongoClient.close();
            Nexora.logger().info("MongoDB connection closed");
        }
    }

}
