package rainyxin.ohmycamera.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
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
    @Unique private double ohmycamera$x, ohmycamera$y;
    @Unique private boolean ohmycamera$haveMouse;

    @Inject(method = {"grabMouse", "releaseMouse"}, at = @At("HEAD"))
    private void ohmycamera$resetMouse(CallbackInfo ci) {
        ohmycamera$haveMouse = false;
        CameraState.rightDown = false;
    }

    @Inject(method = "onMove", at = @At("HEAD"))
    private void ohmycamera$move(long window, double x, double y, CallbackInfo ci) {
        if (CameraState.active && ohmycamera$haveMouse && Minecraft.getInstance().gui.screen() == null) {
            double dx = x - ohmycamera$x, dy = y - ohmycamera$y;
            if (CameraState.rightDown) {
                CameraState.roll = (float)Math.IEEEremainder(CameraState.roll + dx * 0.15, 360.0);
                CameraState.zoom = Math.clamp(CameraState.zoom * (float)Math.exp(-dy * 0.004), 0.2f, 5f);
            } else {
                CameraState.yaw = (float)Math.IEEEremainder(CameraState.yaw + dx * 0.15, 360.0);
                CameraState.pitch = Math.clamp(CameraState.pitch + (float)(dy * 0.15), -90f, 90f);
            }
        }
        ohmycamera$x = x; ohmycamera$y = y; ohmycamera$haveMouse = true;
    }

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void ohmycamera$turn(double time, CallbackInfo ci) {
        if (CameraState.active) { accumulatedDX = 0; accumulatedDY = 0; ci.cancel(); }
    }

    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void ohmycamera$button(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
        if (!CameraState.active || Minecraft.getInstance().gui.screen() != null) return;
        int button = info.button();
        if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) CameraState.rightDown = action != GLFW.GLFW_RELEASE;
        if (action == GLFW.GLFW_PRESS && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) CameraState.capture = true;
        if (action == GLFW.GLFW_PRESS && button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) CameraState.filter = 0;
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT || button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) ci.cancel();
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void ohmycamera$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (!CameraState.active || Minecraft.getInstance().gui.screen() != null || vertical == 0) return;
        CameraState.filter = Math.floorMod(CameraState.filter + (vertical > 0 ? 1 : -1), CameraState.FILTERS.length);
        CameraState.message("Filter: " + CameraState.FILTERS[CameraState.filter]);
        ci.cancel();
    }
}
