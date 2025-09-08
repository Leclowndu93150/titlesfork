package aurilux.titles.integration.betterchats;

import aurilux.titles.api.TitleAPI;
import com.jeremiahbl.bfcrmod.TextFormatter;
import com.jeremiahbl.bfcrmod.events.ChatEventHandler;
import me.neznamy.tab.platforms.forge.ForgeTabCommand;
import me.neznamy.tab.shared.command.TabCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatEventHandler.class)
public class ChatEventHandlerMixin {
    
    @ModifyVariable(method = "onServerChat", at = @At("STORE"), ordinal = 0, name = "beforeMsg", remap = false)
    private MutableComponent injectTitleIntoBeforeMessage(MutableComponent beforeMsg, ServerChatEvent e) {
        try {
            ServerPlayer player = e.getPlayer();
            if (player != null && TitleAPI.hasTitleSet(player)) {
                String beforeMsgString = beforeMsg.getString();

                Component formattedPlayerName = TitleAPI.getFormattedPlayerName(player);

                String plainPlayerName = player.getGameProfile().getName();
                if (beforeMsgString.contains(plainPlayerName)) {
                    int nameIndex = beforeMsgString.indexOf(plainPlayerName);
                    String beforeName = beforeMsgString.substring(0, nameIndex);
                    String afterName = beforeMsgString.substring(nameIndex + plainPlayerName.length());

                    MutableComponent newBeforeMsg = Component.empty();
                    if (!beforeName.isEmpty()) {
                        newBeforeMsg.append(TextFormatter.stringToFormattedText(beforeName));
                    }
                    newBeforeMsg.append(formattedPlayerName);
                    if (!afterName.isEmpty()) {
                        newBeforeMsg.append(TextFormatter.stringToFormattedText(afterName));
                    }
                    
                    return newBeforeMsg;
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return beforeMsg;
    }
}