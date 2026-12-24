package boss.cheats;

import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class TpScreen extends Screen {
    private int found;

    public TpScreen() {
        super(Text.literal("Gracze"));
    }

    @Override
    protected void init() {
        found = 0;
        var server = client.getServer();
        if (server == null || client.player == null) return;
        var myId = client.player.getUuid();
        for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
            var targetId = other.getUuid();
            if (targetId.equals(myId)) continue;
            int x = width / 2 - 154 + (found % 2) * 156;
            int y = 30 + (found / 2) * 22;
            addDrawableChild(ButtonWidget.builder(Text.literal(other.getName().getString()), b -> {
                server.execute(() -> {
                    ServerPlayerEntity me = server.getPlayerManager().getPlayer(myId);
                    ServerPlayerEntity target = server.getPlayerManager().getPlayer(targetId);
                    if (me == null || target == null) return;
                    me.teleport(target.getServerWorld(), target.getX(), target.getY(), target.getZ(),
                            Set.of(), target.getYaw(), target.getPitch(), true);
                });
                close();
            }).dimensions(x, y, 116, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("EQ"),
                    b -> client.setScreen(new InvScreen(targetId))).dimensions(x + 118, y, 34, 20).build());
            found++;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF);
        if (found == 0) {
            context.drawCenteredTextWithShadow(textRenderer, "Brak innych graczy. Otwórz świat na LAN.", width / 2, 40, 0xAAAAAA);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
