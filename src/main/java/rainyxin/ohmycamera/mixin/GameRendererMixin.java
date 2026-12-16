package rainyxin.ohmycamera.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rainyxin.ohmycamera.CameraState;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void ohmycamera$capture(DeltaTracker delta, boolean renderLevel, CallbackInfo ci) {
        if (CameraState.active && CameraState.capture) { CameraState.capture = false; CameraState.takePhoto(); }
    }
}
