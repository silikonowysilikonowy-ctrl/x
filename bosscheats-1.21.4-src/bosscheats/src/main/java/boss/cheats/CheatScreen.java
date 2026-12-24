package boss.cheats;

import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CheatScreen extends Screen {
    private static Vec3d waypoint;
    private static net.minecraft.registry.RegistryKey<World> waypointWorld;
    private int slot;

    public CheatScreen() {
        super(Text.literal("BossCheats"));
    }

    @Override
    protected void init() {
        slot = 0;
        for (Cheat c : Cheat.values()) {
            add(label(c), b -> {
                c.on = !c.on;
                b.setMessage(Text.literal(label(c)));
            });
        }
        add("§bGracze: TP / EQ...", b -> client.setScreen(new TpScreen()));
        action("Ulecz", p -> {
            p.setHealth(p.getMaxHealth());
            p.getHungerManager().setFoodLevel(20);
            p.clearStatusEffects();
        });
        action("Ustaw dzień", p -> p.getServerWorld().setTimeOfDay(1000));
        action("Czysta pogoda", p -> p.getServerWorld().setWeather(12000, 0, false, false));
        action("Zabij potwory (64)", p -> {
            for (LivingEntity e : Effects.mobs(p, 64)) e.kill(p.getServerWorld());
        });
        action("Duplikuj item z ręki", p -> {
            ItemStack held = p.getMainHandStack();
            if (!held.isEmpty()) p.giveItemStack(held.copy());
        });
        action("+30 poziomów XP", p -> p.addExperienceLevels(30));
        action("Zapisz waypoint", p -> {
            waypoint = p.getPos();
            waypointWorld = p.getServerWorld().getRegistryKey();
        });
        action("TP do waypointa", p -> {
            if (waypoint != null && p.getServerWorld().getRegistryKey() == waypointWorld) {
                p.requestTeleport(waypoint.x, waypoint.y, waypoint.z);
            }
        });
    }

    private static String label(Cheat c) {
        return c.label + (c.on ? ": §aON" : ": §cOFF");
    }

    // Three columns, filled left to right.
    private void add(String text, ButtonWidget.PressAction press) {
        int w = Math.min(130, (width - 16) / 3);
        int x = width / 2 - (w * 3 + 4) / 2 + (slot % 3) * (w + 2);
        int y = 20 + (slot / 3) * 20;
        addDrawableChild(ButtonWidget.builder(Text.literal(text), press).dimensions(x, y, w, 19).build());
        slot++;
    }

    private void action(String text, Consumer<ServerPlayerEntity> run) {
        add("§e" + text, b -> {
            var server = client.getServer();
            if (server == null || client.player == null) return;
            var id = client.player.getUuid();
            server.execute(() -> {
                ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
                if (p != null) run.accept(p);
            });
        });
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
