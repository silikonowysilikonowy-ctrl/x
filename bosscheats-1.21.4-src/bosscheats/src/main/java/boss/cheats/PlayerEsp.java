package boss.cheats;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

final class PlayerEsp {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            var server = client.getServer();
            var consumers = context.consumers();
            if (!Cheat.PLAYER_ESP.on || server == null || client.world == null || consumers == null) return;
            var matrices = context.matrixStack();
            Vec3d cam = context.camera().getPos();
            float delta = context.tickCounter().getTickDelta(false);

            for (PlayerEntity p : client.world.getPlayers()) {
                if (p == client.player) continue;
                var serverPlayer = server.getPlayerManager().getPlayer(p.getUuid());
                List<String> lines = new ArrayList<>();
                lines.add(p.getName().getString());
                String level = serverPlayer == null ? "?" : String.valueOf(serverPlayer.experienceLevel);
                lines.add(String.format("HP %.1f/%.0f  Lvl %s  Armor %d",
                        p.getHealth(), p.getMaxHealth(), level, p.getArmor()));
                for (EquipmentSlot slot : ARMOR) {
                    ItemStack s = p.getEquippedStack(slot);
                    if (!s.isEmpty()) lines.add(s.getName().getString());
                }
                ItemStack held = p.getMainHandStack();
                if (!held.isEmpty()) lines.add("Ręka: " + held.getName().getString() + " x" + held.getCount());

                Vec3d pos = p.getLerpedPos(delta).add(0, p.getHeight() + 0.8, 0).subtract(cam);
                matrices.push();
                matrices.translate(pos.x, pos.y, pos.z);
                matrices.multiply(context.camera().getRotation());
                matrices.scale(0.025f, -0.025f, 0.025f);
                Matrix4f m = matrices.peek().getPositionMatrix();
                int y = -10 * lines.size();
                for (String line : lines) {
                    float x = -client.textRenderer.getWidth(line) / 2f;
                    client.textRenderer.draw(line, x, y, 0xFFFFFFFF, false, m, consumers,
                            TextRenderer.TextLayerType.SEE_THROUGH, 0x60000000,
                            LightmapTextureManager.MAX_LIGHT_COORDINATE);
                    y += 10;
                }
                matrices.pop();
            }
        });
    }
}
