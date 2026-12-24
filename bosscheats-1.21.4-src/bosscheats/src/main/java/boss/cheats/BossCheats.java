package boss.cheats;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.server.network.ServerPlayerEntity;
import org.lwjgl.glfw.GLFW;

public class BossCheats implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding menu = key("Menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        KeyBinding fly = key("Latanie", GLFW.GLFW_KEY_G);
        KeyBinding aura = key("Kill aura", GLFW.GLFW_KEY_R);

        KeyBinding xray = key("X-ray", GLFW.GLFW_KEY_X);
        boolean[] xrayShown = {false};

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (xray.wasPressed()) Cheat.XRAY.on = !Cheat.XRAY.on;
            boolean active = Cheat.XRAY.on && client.isInSingleplayer();
            if (active != xrayShown[0] && client.world != null) {
                xrayShown[0] = active;
                client.chunkCullingEnabled = !active;
                client.worldRenderer.reload();
            }
            while (menu.wasPressed()) client.setScreen(new CheatScreen());
            while (fly.wasPressed()) Cheat.FLY.on = !Cheat.FLY.on;
            while (aura.wasPressed()) Cheat.KILL_AURA.on = !Cheat.KILL_AURA.on;
        });

        // Runs only on the integrated server, so it does nothing on remote servers.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(client.player.getUuid());
            if (player != null && player.isAlive()) Effects.tick(player, server.getTicks());
        });

        PlayerEsp.register();

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!Cheat.HUD.on || client.player == null || !client.isInSingleplayer() || client.options.hudHidden) return;
            int y = 4;
            String pos = String.format("XYZ %.1f / %.1f / %.1f", client.player.getX(), client.player.getY(), client.player.getZ());
            context.drawTextWithShadow(client.textRenderer, pos, 4, y, 0xFFFFFF);
            for (Cheat c : Cheat.values()) {
                if (c.on && c != Cheat.HUD) context.drawTextWithShadow(client.textRenderer, c.label, 4, y += 10, 0x55FF55);
            }
        });
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, code, "BossCheats"));
    }
}
