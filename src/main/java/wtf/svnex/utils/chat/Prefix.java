package wtf.svnex.utils.chat;

import lombok.Getter;
import net.kyori.adventure.text.Component;

@Getter
public enum Prefix {
    DEFAULT("<gradient:#7B68EE:#9370DB>ɴᴇxᴏʀᴀ<white><bold>｜<reset>");

    private final Component component;
    Prefix(String text) {
        component = ChatUtils.color(text);
    }

}
