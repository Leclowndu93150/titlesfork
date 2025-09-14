package aurilux.titles.integration.tab;

import aurilux.titles.api.TitleAPI;
import aurilux.titles.common.TitlesMod;
import me.neznamy.tab.shared.TAB;
import me.neznamy.tab.shared.platform.TabPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.List;

@Mod.EventBusSubscriber(modid = TitlesMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TabEvents {

    private static int tickCounter = 0;
    private static final int REFRESH_INTERVAL = 100; // ticks, 100 = 5 seconds

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getServer().execute(() -> setNickname(player));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        tickCounter++;
        if (tickCounter >= REFRESH_INTERVAL) {
            tickCounter = 0;

            if (event.getServer() != null) {
                for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
                    setNickname(player);
                }
            }
        }
    }

    public static void setNickname(ServerPlayer player) {
        Component formattedPlayerName = TitleAPI.getFormattedPlayerName(player);
        setTablistNickname(player, formattedPlayerName);
    }

    public static void setTablistNickname(ServerPlayer player, @Nullable Component displayName) {
        String playerName = player.getGameProfile().getName();
        String displayString = componentToLegacyString(displayName, playerName);
        setTablistNickname(player, displayString);
    }

    public static void setTablistNickname(ServerPlayer player, @Nullable String displayName) {
        String playerName = player.getGameProfile().getName();
        String property = "customtabname";

        String[] currentProperty = TAB.getInstance().getConfiguration().getUsers().getProperty(playerName, property, null, null);
        if (currentProperty.length > 0 && String.valueOf(displayName).equals(String.valueOf(currentProperty[0]))) {
            return;
        }

        TAB.getInstance().getConfiguration().getUsers().setProperty(playerName, property, null, null, displayName);

        TabPlayer tabPlayer = TAB.getInstance().getPlayer(player.getUUID());
        if (tabPlayer != null) {
            TAB.getInstance().getFeatureManager().onGroupChange(tabPlayer);
        }
    }


    private static String componentToLegacyString(@Nullable Component component, String playerName) {
        String title = "";

        if (component != null) {
            List<Component> siblings = component.getSiblings();
            if (!siblings.isEmpty()) {
                title = formatComponentLegacy(siblings.get(0));
            }
        }

        String display;
        if (!title.isEmpty()) {
            display = playerName + " " + title;
        } else {
            display = playerName;
        }

        return display;
    }


    private static String formatComponentLegacy(Component component) {
        StringBuilder result = new StringBuilder();
        var style = component.getStyle();

        if (style.getColor() != null) {
            result.append("&#").append(String.format("%06X", style.getColor().getValue()));
        }
        if (style.isBold()) result.append("&l");
        if (style.isItalic()) result.append("&o");
        if (style.isUnderlined()) result.append("&n");
        if (style.isStrikethrough()) result.append("&m");
        if (style.isObfuscated()) result.append("&k");

        String baseText;
        try {
            baseText = (String) Component.class.getMethod("getContents").invoke(component);
        } catch (Exception e) {
            baseText = component.getString();
        }

        result.append(baseText);
        return result.toString();
    }
}