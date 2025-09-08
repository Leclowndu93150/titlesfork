package aurilux.titles.integration.tab;

import aurilux.titles.api.TitleAPI;
import aurilux.titles.common.TitlesMod;
import me.neznamy.tab.shared.TAB;
import me.neznamy.tab.shared.platform.TabPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.*;

@Mod.EventBusSubscriber(modid = TitlesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TabEvents {

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getServer().execute(() -> setNickname(player));
        }
    }

    public static void setNickname(ServerPlayer player) {
        Component formattedPlayerName = TitleAPI.getFormattedPlayerName(player);
        setTablistNickname(player, formattedPlayerName);
    }

    public static void setTablistNickname(ServerPlayer player, @Nullable Component displayName) {
        String displayString = null;
        if (displayName != null) {
            displayString = componentToLegacyString(displayName);
        }
        setTablistNickname(player, displayString);
    }

    public static void setTablistNickname(ServerPlayer player, @Nullable String displayName) {
        String playerName = player.getGameProfile().getName();
        String property = "customtabname";

        String[] currentProperty = TAB.getInstance().getConfiguration().getUsers().getProperty(playerName, property, null, null);
        if (currentProperty.length > 0 && String.valueOf(displayName).equals(String.valueOf(currentProperty[0]))) return;

        TAB.getInstance().getConfiguration().getUsers().setProperty(playerName, property, null, null, displayName);

        TabPlayer tabPlayer = TAB.getInstance().getPlayer(player.getUUID());
        if (tabPlayer != null) {
            TAB.getInstance().getFeatureManager().onGroupChange(tabPlayer);
        }
    }

    private static String componentToLegacyString(Component component) {
        StringBuilder result = new StringBuilder();

        result.append(component.getString());

        Map<String, List<Component>> textToComponents = new HashMap<>();
        for (Component sibling : component.getSiblings()) {
            String text = sibling.getString();
            textToComponents.computeIfAbsent(text, k -> new ArrayList<>()).add(sibling);
        }

        for (List<Component> components : textToComponents.values()) {
            Component chosen = components.get(0);

            if (components.size() > 1) {
                for (Component comp : components) {
                    if (comp.getStyle().getColor() != null) {
                        chosen = comp;
                        break;
                    }
                }
            }

            Style style = chosen.getStyle();

            if (style.getColor() != null) {
                result.append("&#").append(String.format("%06X", style.getColor().getValue()));
            }

            if (style.isBold()) result.append("&l");
            if (style.isItalic()) result.append("&o");
            if (style.isUnderlined()) result.append("&n");
            if (style.isStrikethrough()) result.append("&m");
            if (style.isObfuscated()) result.append("&k");

            result.append(chosen.getString());
        }

        return result.toString();
    }
}