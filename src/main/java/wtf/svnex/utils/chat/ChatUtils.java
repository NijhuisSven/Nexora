package wtf.svnex.utils.chat;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.Locale;

@UtilityClass
public class ChatUtils {

    private final MiniMessage MINI_MESSAGE = MiniMessage.builder()
            .tags(TagResolver.builder()
                    .resolver(TagResolver.standard())
                    .tag("primary", Tag.styling(TextColor.color(0x7B68EE)))
                    .tag("secondary", Tag.styling(TextColor.color(0x9370DB)))
                    .tag("danger", Tag.styling(TextColor.color(0xFF1A2E)))
                    .tag("success", Tag.styling(TextColor.color(0x26FF1A)))
                    .build())
            .build();

    private final PlainTextComponentSerializer PLAIN_TEXT = PlainTextComponentSerializer.plainText();

    private final NumberFormat NUMBER_FORMAT = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);

    static {
        NUMBER_FORMAT.setMaximumFractionDigits(2);
    }

    public @NotNull Component color(String message) {
        return MINI_MESSAGE.deserialize(message).decoration(TextDecoration.ITALIC, false);
    }

    public Component color(String message, TagResolver... placeholders) {
        return MINI_MESSAGE.deserialize(message, placeholders).decoration(TextDecoration.ITALIC, false);
    }

    public Component prefixed(String message) {
        return prefixed(Prefix.DEFAULT, message);
    }

    public Component prefixed(String message, TagResolver... placeholders) {
        return prefixed(Prefix.DEFAULT, message, placeholders);
    }

    public Component prefixed(Prefix prefix, String message) {
        return prefix.component().append(color(message));
    }

    public Component prefixed(Prefix prefix, String message, TagResolver... placeholders) {
        return prefix.component().append(color(message, placeholders));
    }

    public String plainText(Component component) {
        return PLAIN_TEXT.serialize(component);
    }

}
