package rainyxin.ohmycamera.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rainyxin.ohmycamera.CameraState;

@Mixin(MouseHandler.class)
public abstract class MouseMixin {
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;
    @Unique private boolean ohmycamera$mouseReady;

    @Inject(method = {"grabMouse", "releaseMouse"}, at = @At("HEAD"))
    private void ohmycamera$resetMouse(CallbackInfo ci) {
        ohmycamera$mouseReady = false;
        CameraState.rightDown = false;
    }

    @Inject(method = "onMove", at = @At("HEAD"))
    private void ohmycamera$move(long window, double x, double y, double dx, double dy, CallbackInfo ci) {
        if (CameraState.active && Minecraft.getInstance().gui.screen() == null && ohmycamera$mouseReady) {
            if (CameraState.rightDown) {
                CameraState.roll = (float)Math.IEEEremainder(CameraState.roll + dx * 0.15, 360.0);
                CameraState.zoom = Math.clamp(CameraState.zoom * (float)Math.exp(-dy * 0.004), 0.2f, 5f);
            } else {
                CameraState.yaw = (float)Math.IEEEremainder(CameraState.yaw + dx * 0.15, 360.0);
                CameraState.pitch = Math.clamp(CameraState.pitch + (float)(dy * 0.15), -90f, 90f);
            }
        }
        ohmycamera$mouseReady = Minecraft.getInstance().gui.screen() == null;
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void ohmycamera$turn(double time, CallbackInfo ci) {
        if (CameraState.active) { accumulatedDX = 0; accumulatedDY = 0; ci.cancel(); }
    }

    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void ohmycamera$button(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (!CameraState.active || Minecraft.getInstance().gui.screen() != null) return;
        int button = info.button();
        if (button == InputConstants.MOUSE_BUTTON_RIGHT) CameraState.rightDown = action != InputConstants.RELEASE;
        if (action == InputConstants.PRESS && button == InputConstants.MOUSE_BUTTON_LEFT) CameraState.capture = true;
        if (action == InputConstants.PRESS && button == InputConstants.MOUSE_BUTTON_MIDDLE) CameraState.filter = 0;
        if (button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT || button == InputConstants.MOUSE_BUTTON_MIDDLE) ci.cancel();
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void ohmycamera$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (!CameraState.active || Minecraft.getInstance().gui.screen() != null || vertical == 0) return;
        CameraState.filter = Math.floorMod(CameraState.filter + (vertical > 0 ? 1 : -1), CameraState.FILTERS.length);
        CameraState.message("Filter: " + CameraState.FILTERS[CameraState.filter]);
        ci.cancel();
    }
}
