package wtf.svnex.core.configuration;

import wtf.svnex.Nexora;
import lombok.Getter;
import lombok.SneakyThrows;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.File;
import java.io.IOException;

@Getter
public class ConfigurationLoader<T> {

    private final ObjectMapper<T> mapper;
    private final YamlConfigurationLoader loader;
    private CommentedConfigurationNode node;

    private T config;

    @SneakyThrows
    private ConfigurationLoader(File file, Class<T> type) {
        File directory = file.getParentFile();
        if (!directory.exists()) {
            directory.mkdirs();
        }

        loader = YamlConfigurationLoader.builder()
                .path(file.toPath())
                .nodeStyle(NodeStyle.BLOCK)
                .indent(2)
                .build();

        try {
            node = this.loader.load();
        } catch (IOException e) {
            throw new RuntimeException("Couldn't load configuration!", e);
        }

        mapper = ObjectMapper.factory().get(type);
        config = mapper.load(node);

        save();
    }

    public static <T> ConfigurationLoader<T> from(File file, Class<T> type) {
        return new ConfigurationLoader<>(file, type);
    }

    public static <T> ConfigurationLoader<T> from(String name, Class<T> type) {
        return from(new File(Nexora.plugin().getDataFolder(), name), type);
    }

    public void save() {
        try {
            this.mapper.save(config, node);
            this.loader.save(this.node);
        } catch (final ConfigurateException ignored) {}
    }

    public void reload() {
        try {
            node = loader.load();
            config = mapper.load(node);
        } catch (final IOException ignored) {}
    }

}
