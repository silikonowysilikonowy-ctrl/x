package boss.cheats;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class InvScreen extends Screen {
    private final UUID target;
    private volatile List<ItemStack> items = List.of();
    private volatile String info = "Ładowanie...";

    public InvScreen(UUID target) {
        super(Text.literal("EQ gracza"));
        this.target = target;
    }

    @Override
    protected void init() {
        refresh();
    }

    @Override
    public void tick() {
        refresh();
    }

    private void refresh() {
        var server = client.getServer();
        if (server == null) return;
        server.execute(() -> {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(target);
            if (p == null) {
                info = "Gracz wyszedł";
                items = List.of();
                return;
            }
            List<ItemStack> copy = new ArrayList<>();
            for (int i = 0; i < p.getInventory().size(); i++) copy.add(p.getInventory().getStack(i).copy());
            items = copy;
            info = String.format("%s  HP %.1f/%.0f  Lvl %d  Armor %d  Głód %d", p.getName().getString(),
                    p.getHealth(), p.getMaxHealth(), p.experienceLevel, p.getArmor(),
                    p.getHungerManager().getFoodLevel());
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, info, width / 2, 20, 0xFFFFFF);
        List<ItemStack> shown = items;
        ItemStack hovered = ItemStack.EMPTY;
        int left = width / 2 - 81;
        for (int i = 0; i < shown.size() && i < 41; i++) {
            int x;
            int y;
            if (i < 9) {           // hotbar
                x = left + i * 18;
                y = 130;
            } else if (i < 36) {   // plecak
                x = left + (i % 9) * 18;
                y = 70 + (i / 9 - 1) * 18;
            } else if (i < 40) {   // zbroja: głowa po lewej
                x = left + (39 - i) * 18;
                y = 42;
            } else {               // druga ręka
                x = left + 8 * 18;
                y = 42;
            }
            ItemStack s = shown.get(i);
            context.fill(x, y, x + 17, y + 17, 0x80808080);
            context.drawItem(s, x, y);
            context.drawStackOverlay(textRenderer, s, x, y);
            if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) hovered = s;
        }
        if (!hovered.isEmpty()) context.drawItemTooltip(textRenderer, hovered, mouseX, mouseY);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
