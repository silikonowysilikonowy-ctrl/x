package boss.cheats.mixin;

import boss.cheats.Cheat;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class XrayMixin {
    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private static void bosscheats$xray(BlockState state, BlockState other, Direction side,
                                        CallbackInfoReturnable<Boolean> cir) {
        if (!Cheat.XRAY.on || !MinecraftClient.getInstance().isInSingleplayer()) return;
        String id = Registries.BLOCK.getId(state.getBlock()).getPath();
        boolean wanted = id.endsWith("_ore") || state.isOf(Blocks.ANCIENT_DEBRIS)
                || state.isOf(Blocks.SPAWNER) || state.isOf(Blocks.CHEST);
        cir.setReturnValue(wanted);
    }
}
