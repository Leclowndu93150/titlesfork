package aurilux.titles.api;

import aurilux.titles.common.core.TitleManager;
import aurilux.titles.common.core.TitlesCapability;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Set;

public class TitleAPI {
    
    @Nullable
    public static Title getCurrentTitle(Player player) {
        LazyOptional<TitlesCapability> cap = TitleManager.getCapability(player);
        return cap.map(TitlesCapability::getDisplayTitle).orElse(Title.NULL_TITLE);
    }
    
    @Nullable
    public static String getCurrentTitleText(Player player) {
        Title title = getCurrentTitle(player);
        if (title == null || title.isNull()) {
            return null;
        }
        
        LazyOptional<TitlesCapability> cap = TitleManager.getCapability(player);
        return cap.map(titlesCapability -> {
            Component component = title.getTextComponent(titlesCapability.getGenderSetting());
            return component.getString();
        }).orElse(null);
    }
    
    @Nullable
    public static Component getCurrentTitleComponent(Player player) {
        Title title = getCurrentTitle(player);
        if (title == null || title.isNull()) {
            return null;
        }
        
        LazyOptional<TitlesCapability> cap = TitleManager.getCapability(player);
        return cap.map(titlesCapability -> title.getTextComponent(titlesCapability.getGenderSetting())).orElse(null);
    }
    
    public static Component getFormattedPlayerName(Player player) {
        LazyOptional<TitlesCapability> cap = TitleManager.getCapability(player);
        return cap.map(titlesCapability -> {
            Title displayTitle = titlesCapability.getDisplayTitle();
            return TitleManager.getFormattedDisplayName(displayTitle, player, titlesCapability);
        }).orElse(player.getName().copy());
    }
    
    public static boolean hasTitle(Player player, ResourceLocation titleId) {
        LazyOptional<TitlesCapability> cap = TitleManager.getCapability(player);
        return cap.map(titlesCapability -> {
            Title title = TitleManager.getTitle(titleId);
            return titlesCapability.getObtainedTitles().contains(title);
        }).orElse(false);
    }
    
    public static boolean hasTitle(Player player, String titleId) {
        return hasTitle(player, new ResourceLocation(titleId));
    }
    
    public static Set<Title> getAllPlayerTitles(Player player) {
        LazyOptional<TitlesCapability> cap = TitleManager.getCapability(player);
        return cap.map(TitlesCapability::getObtainedTitles).orElse(Set.of());
    }
    
    public static Map<ResourceLocation, Title> getAllTitles() {
        return TitleManager.getAllTitles();
    }
    
    public static boolean isPrefixTitle(Player player) {
        Title title = getCurrentTitle(player);
        return title != null && !title.isNull() && title.isPrefix();
    }
    
    public static boolean hasTitleSet(Player player) {
        Title title = getCurrentTitle(player);
        return title != null && !title.isNull();
    }
    
    @Nullable
    public static String getPlayerNickname(Player player) {
        LazyOptional<TitlesCapability> cap = TitleManager.getCapability(player);
        return cap.map(titlesCapability -> {
            String nickname = titlesCapability.getNickname();
            return nickname.isEmpty() ? null : nickname;
        }).orElse(null);
    }
    
    public static void setPlayerTitle(ServerPlayer player, ResourceLocation titleId) {
        TitleManager.setDisplayTitle(player, titleId);
    }
    
    public static void setPlayerTitle(ServerPlayer player, String titleId) {
        setPlayerTitle(player, new ResourceLocation(titleId));
    }
    
    public static void unlockTitle(ServerPlayer player, ResourceLocation titleId) {
        TitleManager.unlockTitle(player, titleId);
    }
    
    public static void unlockTitle(ServerPlayer player, String titleId) {
        unlockTitle(player, new ResourceLocation(titleId));
    }
}