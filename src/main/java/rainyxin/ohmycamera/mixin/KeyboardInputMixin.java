package rainyxin.ohmycamera.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rainyxin.ohmycamera.CameraState;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
    @Inject(method = "tick", at = @At("TAIL"))
    private void ohmycamera$tick(CallbackInfo ci) {
        if (!CameraState.active) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) { CameraState.active = false; return; }
        if (mc.gui.screen() == null) CameraState.move(keyPresses);
        keyPresses = Input.EMPTY;
        moveVector = Vec2.ZERO;
    }
}
