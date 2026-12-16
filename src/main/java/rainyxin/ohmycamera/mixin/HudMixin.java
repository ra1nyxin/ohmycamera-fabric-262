package rainyxin.ohmycamera.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rainyxin.ohmycamera.CameraState;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void ohmycamera$filter(GuiGraphicsExtractor gui, DeltaTracker delta, CallbackInfo ci) {
        if (CameraState.active && CameraState.filter != 0) gui.fill(0, 0, gui.guiWidth(), gui.guiHeight(), CameraState.FILTERS[CameraState.filter]);
    }
}
