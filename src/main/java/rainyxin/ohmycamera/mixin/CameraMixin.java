package rainyxin.ohmycamera.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import rainyxin.ohmycamera.CameraState;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPosition(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow private boolean detached;
    @Inject(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;alignWithEntity(F)V", shift = At.Shift.AFTER))
    private void ohmycamera$update(DeltaTracker delta, CallbackInfo ci) {
        if (!CameraState.active) return;
        setPosition(CameraState.x, CameraState.y, CameraState.z);
        setRotation(CameraState.yaw, CameraState.pitch);
        ((Camera)(Object)this).rotation().rotateZ((float)Math.toRadians(CameraState.roll));
        detached = true;
    }
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void ohmycamera$zoom(float partial, CallbackInfoReturnable<Float> ci) {
        if (CameraState.active) ci.setReturnValue(Math.clamp(ci.getReturnValue() / CameraState.zoom, 1f, 179f));
    }
}
